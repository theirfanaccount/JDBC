// Transactions: bank transfer (all or nothing)
package com.jdbc;

import java.sql.*;
import java.util.Scanner;

public class Day8 {
    private static final String URL = "jdbc:mysql://localhost:3306/bank";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Your_pass";

    // One query for both accounts: a negative amount debits, a positive amount credits
    private static final String UPDATE_BALANCE =
            "UPDATE `accounts` SET `balance` = `balance` + ? WHERE `name` = ?";
    private static final String SELECT_BALANCE =
            "SELECT `balance` FROM `accounts` WHERE `name` = ?";
    private static final String SELECT_ALL =
            "SELECT * FROM `accounts`";

    // ---------- Main ----------
    public static void main(String[] args) {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return;
        }

        // Connection and Scanner are closed automatically
        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             Scanner scan = new Scanner(System.in)) {

            displayAccounts(con);

            con.setAutoCommit(false);              // start the transaction
            try {
                transfer(con, scan);
            } catch (SQLException e) {
                con.rollback();                    // any database error undoes everything
                System.out.println("Database error, transaction rolled back: " + e.getMessage());
            }

            displayAccounts(con);

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ---------- Transaction ----------
    private static void transfer(Connection con, Scanner scan) throws SQLException {
        String sender = readText(scan, "Enter the sender: ");
        String receiver = readText(scan, "Enter the receiver: ");

        if (sender.equalsIgnoreCase(receiver)) {
            System.out.println("Sender and receiver cannot be the same.");
            return;
        }

        int amount = readPositiveInt(scan, "Enter the amount: ");

        Integer balance = getBalance(con, sender);
        if (balance == null) {
            System.out.println("Sender not found.");
            return;
        }
        if (balance < amount) {
            System.out.println("Insufficient balance. Available: " + balance);
            return;
        }

        int debited = updateBalance(con, sender, -amount);    // step 1: take from sender
        int credited = updateBalance(con, receiver, amount);  // step 2: give to receiver

        // Both updates must change exactly 1 row, and the user must confirm
        boolean updatesOk = (debited == 1 && credited == 1);
        if (!updatesOk) {
            System.out.println("Sender or receiver not found.");
        }

        if (updatesOk && askYesNo(scan, "Do you want to continue the transaction? (Yes/No): ")) {
            con.commit();                          // save both changes
            System.out.println("Transaction is successful");
        } else {
            con.rollback();                        // undo both changes
            System.out.println("Transaction is unsuccessful");
        }
    }

    // ---------- Database ----------
    // Returns the balance, or null if the account does not exist
    private static Integer getBalance(Connection con, String name) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SELECT_BALANCE)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("balance");
                }
                return null;
            }
        }
    }

    // Common for both the sender and the receiver
    private static int updateBalance(Connection con, String user, int amount) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(UPDATE_BALANCE)) {
            ps.setInt(1, amount);
            ps.setString(2, user);
            return ps.executeUpdate();
        }
    }

    private static void displayAccounts(Connection con) throws SQLException {
        String line = "-".repeat(24);
        System.out.println(line);

        try (PreparedStatement ps = con.prepareStatement(SELECT_ALL);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                System.out.printf("|%-3d |%-10s |%-5d|%n",
                        rs.getInt("acc_id"),
                        rs.getString("name"),
                        rs.getInt("balance"));
            }
        }
        System.out.println(line);
    }

    // ---------- Input ----------
    private static String readText(Scanner scan, String prompt) {
        System.out.print(prompt);
        return scan.nextLine().trim();
    }

    // Keeps asking until the user enters a whole number greater than 0
    private static int readPositiveInt(Scanner scan, String prompt) {
        while (true) {
            try {
                int value = Integer.parseInt(readText(scan, prompt));
                if (value > 0) {
                    return value;
                }
                System.out.println("Amount must be greater than 0.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // Keeps asking until the user types yes/y or no/n
    private static boolean askYesNo(Scanner scan, String prompt) {
        while (true) {
            String answer = readText(scan, prompt);
            if (answer.equalsIgnoreCase("yes") || answer.equalsIgnoreCase("y")) {
                return true;
            }
            if (answer.equalsIgnoreCase("no") || answer.equalsIgnoreCase("n")) {
                return false;
            }
            System.out.println("Please type Yes or No.");
        }
    }
}