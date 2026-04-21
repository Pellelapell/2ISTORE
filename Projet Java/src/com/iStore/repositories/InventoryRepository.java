package com.iStore.repositories;
import com.iStore.models.Inventory;
import com.iStore.repositories.MainRepository;
import com.iStore.models.SessionManager;
import com.iStore.services.InventoryService;
import com.iStore.services.StoreService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class InventoryRepository {

    public static void createInventory(Inventory inventory) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "INSERT INTO Inventory (Name, Store_id) VALUES (?, ?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, inventory.getName());
            statement.setInt(2, inventory.getStoreId());
            statement.executeUpdate();
            System.out.println("DEBUG: Inventory created - " + inventory.getName() + " for Store ID: " + inventory.getStoreId());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to create inventory");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("ERROR SQL: unable to close connection");
            }
        }
    }

    public static List<Inventory> readInventories() {

        Connection conn = MainRepository.createConnection();
        List<Inventory> inventories = new ArrayList<>();

        try {
            ResultSet result = conn.createStatement().executeQuery("SELECT * FROM Inventory");
            while (result.next()) {
                inventories.add(new Inventory(
                        result.getInt("id"),
                        result.getString("Name"),
                        result.getInt("Store_id")
                ));
            }
            System.out.println("DEBUG: Inventories read - " + inventories.size());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read inventories");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("ERROR SQL: unable to close connection");
            }
        }
        return inventories;
    }

    public static void updateInventory(Inventory inventory) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "UPDATE Inventory SET Name = ?, Store_id = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, inventory.getName());
            statement.setInt(2, inventory.getStoreId());
            statement.setInt(3, inventory.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update inventory");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("ERROR SQL: unable to close connection");
            }
        }
    }

    public static void deleteInventory(Inventory inventory) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "DELETE FROM Inventory WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, inventory.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete inventory");
        } finally {
            try {
                if (conn != null) {
                    conn.close();
                }
            } catch (SQLException e) {
                e.printStackTrace();
                System.out.println("ERROR SQL: unable to close connection");
            }
        }
    }

    public static void addInventoryToStore(Scanner scanner) {
        System.out.print("Enter store ID: ");
        int storeId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter inventory name: ");
        String inventoryName = scanner.nextLine();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "INSERT INTO Inventory (Name, Store_id) VALUES (?, ?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, inventoryName);
            statement.setInt(2, storeId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Inventory added successfully!");
            } else {
                System.out.println("\n❌ Failed to add inventory.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to add inventory.");
            StoreService.adminStoreManagerMenu(scanner);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void updateInventory(Scanner scanner) {
        System.out.print("Enter inventory ID to update: ");
        int inventoryId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new inventory name: ");
        String newName = scanner.nextLine();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "UPDATE Inventory SET Name = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, newName);
            statement.setInt(2, inventoryId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Inventory updated successfully!");
            } else {
                System.out.println("\n❌ Inventory not found.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to update inventory.");
            StoreService.adminStoreManagerMenu(scanner);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void deleteInventory(Scanner scanner) {
        System.out.print("Enter inventory ID to delete: ");
        int inventoryId = scanner.nextInt();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "DELETE FROM Inventory WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, inventoryId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Inventory deleted successfully!");
            } else {
                System.out.println("\n❌ Inventory not found.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to delete inventory.");
            StoreService.adminStoreManagerMenu(scanner);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void showInventory(Scanner scanner) {
        System.out.print("Enter store ID to show inventories: ");
        int storeId = scanner.nextInt();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "SELECT id, Name FROM Inventory WHERE Store_id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, storeId);
            ResultSet resultSet = statement.executeQuery();

            System.out.println("📦 Inventories in store " + storeId + ":");
            boolean hasInventories = false;
            while (resultSet.next()) {
                hasInventories = true;
                int id = resultSet.getInt("id");
                String name = resultSet.getString("Name");
                System.out.println(" - ID: " + id + ", Name: " + name);
            }

            if (!hasInventories) {
                System.out.println("\n❌ No inventories found in this store.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to fetch inventories.");
            StoreService.adminStoreManagerMenu(scanner);
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.adminStoreManagerMenu(scanner);
    }
}