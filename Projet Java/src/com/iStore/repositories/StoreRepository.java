package com.iStore.repositories;
import com.iStore.models.Store;
import com.iStore.models.SessionManager;
import com.iStore.services.StoreService;
import com.iStore.services.UserService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class StoreRepository {

    public static void createStore(Store store) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "INSERT INTO Store (Name) VALUES (?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, store.getName());
            statement.executeUpdate();
            System.out.println("DEBUG: Store created - " + store.getName());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to create store");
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

    public static List<Store> readStores() {

        Connection conn = MainRepository.createConnection();
        List<Store> stores = new ArrayList<>();

        try {
            ResultSet result = conn.createStatement().executeQuery("SELECT * FROM Store");
            while (result.next()) {
                stores.add(new Store(
                        result.getInt("id"),
                        result.getString("Name")
                ));
            }
            System.out.println("DEBUG: Stores read - " + stores.size());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read stores");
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
        return stores;
    }

    public static void updateStore(Store store) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "UPDATE Store SET Name = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, store.getName());
            statement.setInt(2, store.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update store");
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

    public static void deleteStore(Store store) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "DELETE FROM Store WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, store.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete store");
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

    public static void displayStoreEmployees(Scanner scanner) {
        System.out.print("Enter store ID: ");
        int storeId = scanner.nextInt();

        Connection conn = MainRepository.createConnection();

        try {
            String query = """
            SELECT e.id, e.Username, u.Email
            FROM Employee e
            JOIN User u ON e.User_id = u.id
            WHERE e.Store_id = ?;
        """;

            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, storeId);
            ResultSet resultSet = statement.executeQuery();

            System.out.println("\n👥 Employees in store " + storeId + ":");
            boolean hasEmployees = false;

            while (resultSet.next()) {
                hasEmployees = true;
                int employeeId = resultSet.getInt("id");
                String username = resultSet.getString("Username");
                String email = resultSet.getString("Email");

                System.out.println("🆔 " + employeeId + " | " + username + " | " + email);
            }

            if (!hasEmployees) {
                System.out.println("\n❌ No employees found in this store.");
                StoreService.adminStoreManagerMenu(scanner);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void createStore(Scanner scanner) {
        System.out.print("Enter store name: ");
        String storeName = scanner.nextLine();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "INSERT INTO Store (Name) VALUES (?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, storeName);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Store created successfully!");
            } else {
                System.out.println("\n❌ Failed to create store.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to create store.");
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

    public static void updateStore(Scanner scanner) {
        System.out.print("Enter store ID to update: ");
        int storeId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new store name: ");
        String newName = scanner.nextLine();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "UPDATE Store SET Name = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, newName);
            statement.setInt(2, storeId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Store updated successfully!");
            } else {
                System.out.println("\n❌ Store not found.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to update store.");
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

    public static void deleteStore(Scanner scanner) {
        System.out.print("Enter store ID to delete: ");
        int storeId = scanner.nextInt();

        Connection conn = MainRepository.createConnection();
        try {
            String query = "DELETE FROM Store WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, storeId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Store deleted successfully!");
            } else {
                System.out.println("\n❌ Store not found.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to delete store.");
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

    public static void showStores(Scanner scanner) {
        Connection conn = MainRepository.createConnection();
        try {
            String query = "SELECT id, Name FROM Store";
            PreparedStatement statement = conn.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            System.out.println("\n🏪 Stores:");
            boolean hasStores = false;
            while (resultSet.next()) {
                hasStores = true;
                int id = resultSet.getInt("id");
                String name = resultSet.getString("Name");
                System.out.println(" - ID: " + id + ", Name: " + name);
            }

            if (!hasStores) {
                System.out.println("\n❌ No stores found.");
                StoreService.adminStoreManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to fetch stores.");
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