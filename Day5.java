package com.jdbc;

import java.sql.*;
import java.util.Scanner;

public class Day5 {
    private static final String URL = "jdbc:mysql://localhost:3306/product";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Your_pass";
    private static final String SELECT_QUERY = "SELECT * FROM products";
    private static final String QUERY =
            "INSERT INTO `products` (`product_id`, `name`, `category`, `price`,`stock`, `rating`) "
            + "VALUES (?, ?, ?, ?, ?,?)";

    // Groups the six values into one object
    //The concept is Java Records (introduced as a preview in Java 14 and finalized in Java 16).
    /*
      More broadly, they are designed to model immutable data carriers
       (often called Data Transfer Objects (DTOs) or value objects) without boilerplate code.
     */
    private record Product(int id, String name, String category, double price, int stock,float rating) {}
    //Main
    public static void main(String[] args) {
    	Connection con = null;
    	String choice = null;
    	
        if (!loadDriver()) {
            return;
        }
        try {
			con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
			printTable(con);
		} catch (SQLException e) {
			e.printStackTrace();
			return;
		}
        try (Scanner scan = new Scanner(System.in);) {
        do {
        	
                Product product = readProduct(scan);   // 1. input
                int rows = insertProduct(product,con);     // 2. database
                display(rows);                         // 3. output
                System.out.println("Do you want to add more items(Yes/No):");
                choice = scan.nextLine();
          }
        while(choice.equalsIgnoreCase("Yes"));
        
        
    }
    }
    // ---------- Driver ----------
    public static boolean loadDriver() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return true;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
            return false;
        }
    }

    // ---------- Input ----------
    public static Product readProduct(Scanner scan) {
        int id = readInt(scan, "Enter the product id: ");
        String name = readText(scan, "Enter the product name: ");
        String category = readText(scan, "Enter the category: ");
        double price = readDouble(scan, "Enter the price: ");
        int stock = readInt(scan,"Enter the stock:");
        float rating = readFloat(scan, "Enter the rating: ");
        return new Product(id, name, category, price,stock, rating);
    }

    public static String readText(Scanner scan, String prompt) {
        System.out.print(prompt);
        return scan.nextLine().trim();
    }

    public static int readInt(Scanner scan, String prompt) {
        while (true) {
            try {
                return Integer.parseInt(readText(scan, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a whole number.");
            }
        }
    }

    public static double readDouble(Scanner scan, String prompt) {
        while (true) {
            try {
                return Double.parseDouble(readText(scan, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    public static float readFloat(Scanner scan, String prompt) {
        while (true) {
            try {
                return Float.parseFloat(readText(scan, prompt));
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            }
        }
    }

    // ---------- Database ----------
    private static int insertProduct(Product p,Connection con) {
        try (
             PreparedStatement ps = con.prepareStatement(QUERY)) {

            ps.setInt(1, p.id());
            ps.setString(2, p.name());
            ps.setString(3, p.category());
            ps.setDouble(4, p.price());
            ps.setInt(5,p.stock() );
            ps.setFloat(6, p.rating());

            return ps.executeUpdate();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
            return 0;
        }
    }

    // ---------- Output ----------
    private static void display(int rows) {
        if (rows > 0) {
            System.out.println("Successfully inserted " + rows + " row(s)");
        } else {
            System.out.println("Oops! Nothing was inserted");
        }
    }
    public static void printTable(Connection con) throws SQLException {
    	Statement stamt1 = con.createStatement();	
		ResultSet result = stamt1.executeQuery(SELECT_QUERY);
		while(result.next()) {
			int id = result.getInt("product_id");
			String name = result.getString("name");
			String category = result.getString("category");
			double price = result.getDouble("price");
			int stock = result.getInt("stock");
			float rating = result.getFloat("rating");
			System.out.printf("|%-3d |%-20s %-15s |%-15f |%-5d| %-4f|\n",id,name,category,price,stock,rating);
					
		}
		
    }
}