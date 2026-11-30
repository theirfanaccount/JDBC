package com.jdbc;

import java.sql.*;
import java.util.Scanner;

public class Day7 {
	private static final String URL = "jdbc:mysql://localhost:3306/bank";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "Your_Pass";
	private static Connection con ;
	private static Scanner scan = new Scanner(System.in);

	private static final String UpdateUser =  "UPDATE `accounts` SET `balance` = `balance`+?"
		+ " WHERE `name` = ? ";
	
	public static void main(String[] args) {
		try {
		
			Class.forName("com.mysql.cj.jdbc.Driver");
			
			con = DriverManager.getConnection(URL,USERNAME,PASSWORD);
			displayAccount();
			con.setAutoCommit(false);
			transaction();
			displayAccount();
		
		
		
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		}
		catch(SQLException e) {
			e.printStackTrace();
		}
		
		
	}
	private static void transaction() throws SQLException {
		System.out.println("Enter the sender:");
		String sender = scan.next();
		System.out.println("Enter the reciver:");
		String receiver  = scan.next();
		scan.nextLine();
		System.out.println("Enter the Ammount:");
		int ammount = scan.nextInt();	
		scan.nextLine();
		
		int x = updateBalance(sender, -ammount);
		int y = updateBalance(receiver, ammount);
		if(isConfirm(x,y)) {
			System.out.println("Transaction is successful");
			con.commit();
		}
		else {
			System.out.println("Transaction is unsuccessful");
			con.rollback();
		}
	}
	// Common for both the receiver and sender
	private static int  updateBalance(String user, int ammount) throws SQLException {
		PreparedStatement stmt =  con.prepareStatement(UpdateUser);
		stmt.setInt(1,ammount);
		stmt.setString(2, user);
		
		return stmt.executeUpdate();
	}
	private static void displayAccount() throws SQLException {
		PreparedStatement stmt1 = con.prepareStatement("SELECT * FROM `accounts`");
		ResultSet res = stmt1.executeQuery();
		String line = "-".repeat(24);
		System.out.println(line);
		while(res.next()) {
			int acc_id = res.getInt("acc_id");
			String name = res.getString("name");
			int balance  = res.getInt("balance");
			System.out.printf("|%-3d |%-10s |%-5d|\n",acc_id,name,balance);
		}
		System.out.println(line);
	}
	public static boolean isConfirm(int x,int y) {
		System.out.println("Do you want to continue transaction?(Yes/no):");
		String choice = scan.nextLine().trim();
		return choice.equalsIgnoreCase("Yes") && (x==1) && (y==1);
	}

}
