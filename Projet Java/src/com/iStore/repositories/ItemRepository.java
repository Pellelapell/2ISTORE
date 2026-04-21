package com.iStore.repositories;
import com.iStore.models.Item;
import com.iStore.models.Inventory;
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

/**
 * Repository pour la gestion des articles dans les inventaires.
 * Fournit les opérations CRUD et la gestion du stock.
 */
public class ItemRepository {

    public static void createItem(Item item) {
        String query = "INSERT INTO Items (Name, Price, Inventory_id, Stock) VALUES (?, ?, ?, ?)";
        System.out.println("DEBUG SQL: Query = " + query + " | params: name=" + item.getName()
                + " price=" + item.getPrice() + " inventoryId=" + item.getInventoryId() + " stock=" + item.getStock());

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setInt(3, item.getInventoryId());
            statement.setInt(4, item.getStock());
            int rows = statement.executeUpdate();
            System.out.println("DEBUG SQL: rowsInserted=" + rows);

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to create item");
        }
    }

    public static List<Item> readItems() {
        List<Item> items = new ArrayList<>();
        String query = "SELECT * FROM Items";

        try (Connection conn = MainRepository.createConnection();
             ResultSet result = conn.createStatement().executeQuery(query)) {

            while (result.next()) {
                items.add(new Item(
                        result.getInt("id"),
                        result.getString("Name"),
                        result.getDouble("Price"),
                        result.getInt("Stock"),
                        result.getInt("Inventory_id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read items");
        }
        return items;
    }

    public static void updateItem(Item item) {
        String query = "UPDATE Items SET Name = ?, Price = ?, Inventory_id = ?, Stock = ? WHERE id = ?";
        System.out.println("DEBUG SQL: Update Query = " + query + " | params: id=" + item.getId()
                + " name=" + item.getName() + " price=" + item.getPrice()
                + " inventoryId=" + item.getInventoryId() + " stock=" + item.getStock());

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, item.getName());
            statement.setDouble(2, item.getPrice());
            statement.setInt(3, item.getInventoryId());
            statement.setInt(4, item.getStock());
            statement.setInt(5, item.getId());

            int rows = statement.executeUpdate();
            System.out.println("DEBUG SQL: rowsUpdated=" + rows);

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update item");
        }
    }

    public static void deleteItem(Item item) {
        String query = "DELETE FROM Items WHERE id = ?";
        System.out.println("DEBUG SQL: Delete Query = " + query + " | id=" + item.getId());

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, item.getId());
            int rows = statement.executeUpdate();
            System.out.println("DEBUG SQL: rowsDeleted=" + rows);

        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete item");
        }
    }

    public static List<Item> getItemFromInventory(Inventory inventory) {
        List<Item> items = new ArrayList<>();
        String query = "SELECT * FROM Items WHERE Inventory_id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, inventory.getId());
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    items.add(new Item(
                            result.getInt("id"),
                            result.getString("Name"),
                            result.getDouble("Price"),
                            result.getInt("Stock"),
                            result.getInt("Inventory_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to get items from inventory");
        }
        return items;
    }

    public static void displayStoreItems(Scanner scanner) {
        String userEmail = SessionManager.getCurrentUserEmail();

        try (Connection conn = MainRepository.createConnection()) {
            String query = """
                SELECT it.id, it.Name, it.Price, it.Stock
                FROM Items it
                JOIN Inventory inv ON it.Inventory_id = inv.id
                JOIN Store s ON inv.Store_id = s.id
                JOIN Employee e ON s.id = e.Store_id
                JOIN User u ON e.User_id = u.id
                WHERE u.Email = ?;
            """;

            try (PreparedStatement statement = conn.prepareStatement(query)) {
                statement.setString(1, userEmail);
                try (ResultSet resultSet = statement.executeQuery()) {
                    System.out.println("\n📦 Items in your store:");
                    boolean hasItems = false;

                    while (resultSet.next()) {
                        hasItems = true;
                        int itemId = resultSet.getInt("id");
                        String name = resultSet.getString("Name");
                        double price = resultSet.getDouble("Price");
                        int stock = resultSet.getInt("Stock");
                        System.out.println("🆔 " + itemId + " | " + name + " | 💰 " + price + "€ | Stock: " + stock);
                    }

                    if (!hasItems) {
                        System.out.println("\n❌ No items found in your store.");
                        StoreService.itemManagerMenu(scanner);
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        StoreService.userStoreMenu(scanner);
    }

    private static int getInventoryId(int storeId) {
        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement("SELECT id FROM Inventory WHERE Store_id = ?")) {

            statement.setInt(1, storeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getInt("id");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to get inventory ID.");
        }
        return -1;
    }

    public static void addItemToInventory(Scanner scanner) {
        System.out.print("Enter store ID: ");
        int storeId = scanner.nextInt();
        scanner.nextLine();

        int inventoryId = getInventoryId(storeId);
        if (inventoryId == -1) {
            System.out.println("\n❌ No inventory found for this store.");
            StoreService.itemManagerMenu(scanner);
            return;
        }

        System.out.print("Enter item name: ");
        String itemName = scanner.nextLine();
        System.out.print("Enter item price: ");
        double itemPrice = scanner.nextDouble();
        System.out.print("Enter item stock: ");
        int itemStock = scanner.nextInt();

        if (itemStock < 0) {
            System.out.println("\n❌ Stock cannot be negative.");
            StoreService.itemManagerMenu(scanner);
            return;
        }

        String query = "INSERT INTO Items (Inventory_id, Name, Price, Stock) VALUES (?, ?, ?, ?)";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, inventoryId);
            statement.setString(2, itemName);
            statement.setDouble(3, itemPrice);
            statement.setInt(4, itemStock);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Item added successfully!");
            } else {
                System.out.println("\n❌ Failed to add item.");
                StoreService.itemManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to add item.");
            StoreService.itemManagerMenu(scanner);
        }
        StoreService.itemManagerMenu(scanner);
    }

    public static void updateItemInInventory(Scanner scanner) {
        System.out.print("Enter item ID to update: ");
        int itemId = scanner.nextInt();
        scanner.nextLine();

        System.out.print("Enter new item name: ");
        String newName = scanner.nextLine();
        System.out.print("Enter new item price: ");
        double newPrice = scanner.nextDouble();
        System.out.print("Enter new item stock: ");
        int newStock = scanner.nextInt();

        String query = "UPDATE Items SET Name = ?, Price = ?, Stock = ? WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, newName);
            statement.setDouble(2, newPrice);
            statement.setInt(3, newStock);
            statement.setInt(4, itemId);

            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Item updated successfully!");
            } else {
                System.out.println("\n❌ Item update failed.");
                StoreService.itemManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to update item.");
            StoreService.itemManagerMenu(scanner);
        }
        StoreService.itemManagerMenu(scanner);
    }

    public static void deleteItemFromInventory(Scanner scanner) {
        System.out.print("Enter item ID to delete: ");
        int itemId = scanner.nextInt();

        String query = "DELETE FROM Items WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, itemId);
            int rowsAffected = statement.executeUpdate();
            if (rowsAffected > 0) {
                System.out.println("\n✅ Item deleted successfully!");
            } else {
                System.out.println("\n❌ Item not found.");
                StoreService.itemManagerMenu(scanner);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to delete item.");
            StoreService.itemManagerMenu(scanner);
        }
        StoreService.itemManagerMenu(scanner);
    }

    public static void showItemsInInventory(Scanner scanner) {
        System.out.print("Enter store ID to show items: ");
        int storeId = scanner.nextInt();

        int inventoryId = getInventoryId(storeId);
        if (inventoryId == -1) {
            System.out.println("\n❌ No inventory found for this store.");
            StoreService.itemManagerMenu(scanner);
            return;
        }

        String query = "SELECT id, Name, Price, Stock FROM Items WHERE Inventory_id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, inventoryId);
            try (ResultSet resultSet = statement.executeQuery()) {
                System.out.println("📦 Items in inventory:");
                boolean hasItems = false;
                while (resultSet.next()) {
                    hasItems = true;
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("Name");
                    double price = resultSet.getDouble("Price");
                    int stock = resultSet.getInt("Stock");
                    System.out.println(" - ID: " + id + ", Name: " + name + ", Price: $" + price + ", Stock: " + stock);
                }

                if (!hasItems) {
                    System.out.println("\n❌ No items found in this inventory.");
                    StoreService.itemManagerMenu(scanner);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to fetch items.");
            StoreService.itemManagerMenu(scanner);
        }
        StoreService.itemManagerMenu(scanner);
    }
}