// INOUT parameter with CallableStatement
package com.jdbc;

import java.sql.*;
import java.util.Scanner;

public class Day10 {
    private static final String URL = "jdbc:mysql://localhost:3306/bank";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Your_pass";

    // The procedure has one INOUT parameter:
    // it receives the amount and returns the count in the same parameter
    private static final String CALL_QUERY = "{call CountEmpSal(?)}";

    // ---------- Main ----------
    public static void main(String[] args) {
        // 1. Loading the driver
        if (!loadDriver()) {
            return;
        }

        // Input first: no database connection is held while the user types
        try (Scanner scan = new Scanner(System.in)) {
            int amount = readInt(scan, "Enter the amount: ");
            int result = countAccounts(amount);
            display(amount, result);
        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ---------- Driver ----------
    private static boolean loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return true;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------- Input ----------
    private static int readInt(Scanner scan, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Integer.parseInt(scan.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    // ---------- Database ----------
    private static int countAccounts(int amount) throws SQLException {
        // 2 & 3. Establish the connection and create a CallableStatement
        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             CallableStatement call = con.prepareCall(CALL_QUERY)) {

            // 4. Set the input value and register the same parameter as OUT
            call.setInt(1, amount);
            call.registerOutParameter(1, Types.INTEGER);

            // 5. Execute the CallableStatement
            call.execute();

            // 6. Read the OUT value
            return call.getInt(1);
        }
    }

    // ---------- Output ----------
    private static void display(int amount, int result) {
        System.out.println("The number of people with a balance greater than "
                + amount + " is " + result);
    }
}
