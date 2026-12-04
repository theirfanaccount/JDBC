package com.jdbc;

import java.io.*;
import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

public class Day11P2 {
	private static final String URL = "jdbc:mysql://localhost:3306/school"; 
	private static final String USERNAME = "root";
	private static final String PASSWORD = "Your_pass";
	private static final String UPDATE_CLOB = "UPDATE `students` SET `details` = ? WHERE `id` = ?";
	private static final String PATH = "text/details.txt";
	public static void main(String[] args) {
		// 1.  Loading the Driver
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			System.out.println(e.getMessage());
			return;
		}
		try (Scanner scan = new Scanner(System.in);
				FileReader fr = new FileReader(PATH)) {
			System.out.println("Enter the Student ID:");
			int studentId = scan.nextInt();
			
            updateDetails(studentId,fr);
        }
        catch (SQLException e) {
			e.printStackTrace();
		}
		catch(IOException e) {
			e.printStackTrace();
		}
	}
	private static void updateDetails(int studentId,FileReader fr) throws SQLException {
		try(Connection con = DriverManager.getConnection(URL,USERNAME,PASSWORD);
				PreparedStatement stmt  = con.prepareStatement(UPDATE_CLOB)){
			stmt.setInt(2,studentId);
			stmt.setCharacterStream(1, fr);
			
			int result  = stmt.executeUpdate();
			display(result);
		}
		
	}
	private static void display(int result) {
		if(result>0) {
			System.out.println("Rows updated: "+result);

		}
		else {
			System.out.println("USER_ID NOT FOUND");
		}
	}
	
}
