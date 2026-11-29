// Batch Processing
package com.jdbc;

import java.sql.*;
import java.util.Scanner;

public class Day6 {
    private static final String URL = "jdbc:mysql://localhost:3306/product";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "Root@1234";
    private static final String QUERY =
            "INSERT INTO `products` (`product_id`, `name`, `category`, `price`, `stock`, `rating`) "
            + "VALUES (?, ?, ?, ?, ?, ?)";

    private record Product(int id, String name, String category,
                           double price, int stock, float rating) {}

    // ---------- Main ----------
    public static void main(String[] args) {
        if (!Day5.loadDriver()) {
            return;
        }

        // Connection and Scanner are closed automatically.
        // If the connection fails, the catch below reports it and the program ends.
        try (Connection con = DriverManager.getConnection(URL, USERNAME, PASSWORD);
             Scanner scan = new Scanner(System.in)) {

            Day5.printTable(con);

            try (PreparedStatement ps = con.prepareStatement(QUERY)) {
                String choice;
                do {
                    Product product = readProduct(scan);   // 1. input
                    addToBatch(product, ps);               // 2. queue it (not sent yet)
                    System.out.print("Do you want to add more items (Yes/No): ");
                    choice = scan.nextLine().trim();
                } while (choice.equalsIgnoreCase("Yes"));

                int[] res = ps.executeBatch();             // 3. send everything at once
                System.out.println("Batch result:");
                for (int r : res) {
                    System.out.println(r);
                }
            }

            Day5.printTable(con);                          // table after the insert

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // ---------- Input ----------
    private static Product readProduct(Scanner scan) {
        int id = Day5.readInt(scan, "Enter the product id: ");
        String name = Day5.readText(scan, "Enter the product name: ");
        String category = Day5.readText(scan, "Enter the category: ");
        double price = Day5.readDouble(scan, "Enter the price: ");
        int stock = Day5.readInt(scan, "Enter the stock: ");
        float rating = Day5.readFloat(scan, "Enter the rating: ");
        return new Product(id, name, category, price, stock, rating);
    }

    // ---------- Database ----------
    // Sets the values and adds the row to the batch; nothing is sent to MySQL yet
    private static void addToBatch(Product p, PreparedStatement ps) {
        try {
            ps.setInt(1, p.id());
            ps.setString(2, p.name());
            ps.setString(3, p.category());
            ps.setDouble(4, p.price());
            ps.setInt(5, p.stock());
            ps.setFloat(6, p.rating());

            ps.addBatch();

        } catch (SQLException e) {
            System.out.println("Database error: " + e.getMessage());
        }
    }
}