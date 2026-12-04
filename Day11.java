package com.jdbc;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.*;
import java.util.Scanner;

public class Day11 {
	private static final String URL = "jdbc:mysql://localhost:3306/school"; 
	private static final String USERNAME = "root";
	private static final String PASSWORD = "Root@1234";
	private static final String UPDATE_BLOB = "UPDATE `students` SET `dp` = ? WHERE `id` = ?";
	private static final String PATH = "img/dp.png";
	public static void main(String[] args) {
		// 1.  Loading the Driver
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
		} catch (ClassNotFoundException e) {
			System.out.println(e.getMessage());
			return;
		}
		try(Scanner scan = new Scanner(System.in);
			FileInputStream fli = new FileInputStream(PATH)) {
			System.out.println("Enter the Student ID:");
			int studentId = scan.nextInt();
			
            updateDp(studentId,fli);
        }
        catch (SQLException e) {
			e.printStackTrace();
		}
		catch(IOException e) {
			e.printStackTrace();
		}
	}
	private static void updateDp(int studentId,FileInputStream fli) throws SQLException {
		try(Connection con = DriverManager.getConnection(URL,USERNAME,PASSWORD);
			PreparedStatement stmt  = con.prepareStatement(UPDATE_BLOB)){
			stmt.setInt(2,studentId);
			stmt.setBinaryStream(1, fli);
			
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
