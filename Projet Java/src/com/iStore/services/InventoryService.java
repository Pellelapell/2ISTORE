package com.iStore.services;

import com.iStore.repositories.EmployeeRepository;
import com.iStore.repositories.InventoryRepository;
import com.iStore.repositories.MainRepository;
import com.iStore.models.SessionManager;
import com.iStore.repositories.StoreRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

public class InventoryService {

    public static void updateItemStock(Scanner scanner) {
        String userEmail = SessionManager.getCurrentUserEmail();
        Connection conn = MainRepository.createConnection();

        try {
            String storeQuery = """
                SELECT e.Store_id 
                FROM Employee e
                JOIN User u ON e.User_id = u.id
                WHERE u.email = ?;
            """;

            PreparedStatement storeStatement = conn.prepareStatement(storeQuery);
            storeStatement.setString(1, userEmail);
            ResultSet storeResult = storeStatement.executeQuery();

            if (!storeResult.next()) {
                System.out.println("\n❌ You are not assigned to any store.");
                StoreService.userStoreMenu(scanner);
                return;
            }

            int storeId = storeResult.getInt("Store_id");

            String itemsQuery = """
                SELECT it.id, it.name, it.stock 
                FROM Items it
                JOIN Inventory inv ON it.Inventory_id = inv.id
                WHERE inv.Store_id = ?;
            """;

            PreparedStatement itemsStatement = conn.prepareStatement(itemsQuery);
            itemsStatement.setInt(1, storeId);
            ResultSet itemsResult = itemsStatement.executeQuery();

            System.out.println("\n📦 Items in your store:");
            boolean hasItems = false;

            while (itemsResult.next()) {
                hasItems = true;
                int itemId = itemsResult.getInt("id");
                String name = itemsResult.getString("name");
                int stock = itemsResult.getInt("stock");

                System.out.println("🆔 " + itemId + " | " + name + " | Stock: " + stock);
            }

            if (!hasItems) {
                System.out.println("\n❌ No items found in your store.");
                StoreService.userStoreMenu(scanner);
                return;
            }

            System.out.print("\nEnter the item ID to update: ");
            int itemId = scanner.nextInt();
            System.out.print("\nEnter the new stock quantity: ");
            int newStock = scanner.nextInt();

            if (newStock < 0) {
                System.out.println("\n❌ Stock cannot be negative!");
                StoreService.userStoreMenu(scanner);
                return;
            }

            String updateQuery = """
                UPDATE Items 
                SET stock = ? 
                WHERE id = ? 
                AND Inventory_id IN (
                    SELECT id FROM Inventory WHERE Store_id = ?
                );
            """;

            PreparedStatement updateStatement = conn.prepareStatement(updateQuery);
            updateStatement.setInt(1, newStock);
            updateStatement.setInt(2, itemId);
            updateStatement.setInt(3, storeId);

            int rowsUpdated = updateStatement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("\n✅ Stock updated successfully!");
            } else {
                System.out.println("\n❌ Failed to update stock (item may not be in your store).");
                StoreService.userStoreMenu(scanner);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
                scanner.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.userStoreMenu(scanner);
    }

    public static void InventoryManagerMenu(Scanner scanner) {
        System.out.println("\nInventory Management Menu:");
        System.out.println("\n1. Add an Inventory to the store");
        System.out.println("2. Update an Inventory in the store");
        System.out.println("3. Delete an Inventory from the store");
        System.out.println("4. Show Inventory in a store");
        System.out.println("5. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                InventoryRepository.addInventoryToStore(scanner);
                break;
            case 2:
                InventoryRepository.updateInventory(scanner);
                break;
            case 3:
                InventoryRepository.deleteInventory(scanner);
                break;
            case 4:
                InventoryRepository.showInventory(scanner);
                break;
            case 5:
                StoreService.adminStoreManagerMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                InventoryManagerMenu(scanner);
                break;
        }
    }
}
