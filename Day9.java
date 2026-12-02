package com.jdbc;

import java.sql.CallableStatement;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class Day9 {
	private static final String URL = "jdbc:mysql://localhost:3306/school";
	private static final String USERNAME = "root";
	private static final String PASSWORD = "Root@1234";
	public static void main(String[] args) {
		// 1. loading the Driver
		try {
			Class.forName("com.mysql.cj.jdbc.Driver");
			
		
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
			return;
		}
		// input first
		int studentId;
        try (Scanner scan = new Scanner(System.in)) {
            studentId = readInt(scan, "Enter the id: ");	
				findStudent(studentId);
        }
        catch (SQLException e) {
			e.printStackTrace();
		}
		
	}
	private static void findStudent(int studentId) throws SQLException {
		// 2 & 3. Establishing the connection and Create a CallableStatement
				try(Connection con = DriverManager.getConnection(URL,USERNAME,PASSWORD);
					CallableStatement call = con.prepareCall("{call GetStudentById(?)}")){
					
				// 4. Set value for input parameter
					call.setInt(1, studentId);
					
				// 5. Execute the CallableStatement
					boolean res = call.execute();
					System.out.println(res);
					
					try(ResultSet result = call.getResultSet()){
						
						display(result);
					}
				}
				
	}
	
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
	
	// -------Displaying Output-------
	private static void display(ResultSet result) throws SQLException {
		boolean found = false;
		while(result.next()) {
			found = true;
			int id = result.getInt("id");
			String name = result.getString("name");
			String city  =result.getString("city");
			System.out.printf("%-2d %-10s %-10s",id,name,city);
		}
		if(!found) {
			System.out.println("No Student of this id");
		}
	}
}
