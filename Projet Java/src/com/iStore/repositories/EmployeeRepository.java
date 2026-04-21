package com.iStore.repositories;

import com.iStore.models.Employee;
import com.iStore.models.Inventory;
import com.iStore.services.StoreService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class EmployeeRepository {

    public static void createEmployee(Employee employee) {
        String query = "INSERT INTO Employee (Username, User_id, Store_id) VALUES (?, ?, ?)";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, employee.getUsername());
            statement.setInt(2, employee.getUserId());
            statement.setInt(3, employee.getStoreId());
            statement.executeUpdate();
            System.out.println("DEBUG: Employee created - Username: " + employee.getUsername() +
                    ", User_id: " + employee.getUserId() + ", Store_id: " + employee.getStoreId());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to create employee");
        }
    }

    public static List<Employee> readEmployees() {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM Employee";

        try (Connection conn = MainRepository.createConnection();
             ResultSet result = conn.createStatement().executeQuery(query)) {

            while (result.next()) {
                employees.add(new Employee(
                        result.getInt("id"),
                        result.getString("Username"),
                        result.getInt("User_id"),
                        result.getInt("Store_id")
                ));
            }
            System.out.println("DEBUG: Loaded " + employees.size() + " employees from DB");
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read employees");
        }
        return employees;
    }

    public static void updateEmployee(Employee employee) {
        String query = "UPDATE Employee SET Username = ?, User_id = ?, Store_id = ? WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setString(1, employee.getUsername());
            statement.setInt(2, employee.getUserId());
            statement.setInt(3, employee.getStoreId());
            statement.setInt(4, employee.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update employee");
        }
    }

    public static void deleteEmployee(Employee employee) {
        String query = "DELETE FROM Employee WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, employee.getId());
            statement.executeUpdate();
            System.out.println("DEBUG: Employee deleted - ID: " + employee.getId());
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete employee");
        }
    }

    public static List<Inventory> getInventoriesForEmployee(int userId) {
        List<Inventory> inventories = new ArrayList<>();
        String query = """
            SELECT DISTINCT i.id, i.Name, i.Store_id
            FROM Inventory i
            JOIN Store s ON i.Store_id = s.id
            JOIN Employee e ON s.id = e.Store_id
            WHERE e.User_id = ?
        """;

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    int id = resultSet.getInt("id");
                    String name = resultSet.getString("Name");
                    int storeId = resultSet.getInt("Store_id");
                    inventories.add(new Inventory(id, name, storeId));
                }
            }
            System.out.println("DEBUG: Found " + inventories.size() + " inventories for employee User_id: " + userId);
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to get inventories for employee");
        }
        return inventories;
    }

    public static List<Employee> getEmployeesByStore(int storeId) {
        List<Employee> employees = new ArrayList<>();
        String query = "SELECT * FROM Employee WHERE Store_id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, storeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    employees.add(new Employee(
                            resultSet.getInt("id"),
                            resultSet.getString("Username"),
                            resultSet.getInt("User_id"),
                            resultSet.getInt("Store_id")
                    ));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to get employees by store");
        }
        return employees;
    }

    public static void addEmployeeToStore(int userId, int storeId) {
        String username = getUsernameByUserId(userId);
        if (username == null) {
            System.out.println("ERROR: User not found");
            return;
        }

        String query = "INSERT INTO Employee (User_id, Store_id, Username) VALUES (?, ?, ?)";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, userId);
            statement.setInt(2, storeId);
            statement.setString(3, username);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Employee added to store successfully!");
            } else {
                System.out.println("Failed to add employee to store.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to add employee to store");
        }
    }

    public static void removeEmployeeFromStore(int employeeId) {
        String query = "DELETE FROM Employee WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, employeeId);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Employee removed from store successfully!");
            } else {
                System.out.println("No employee found with that ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to remove employee from store");
        }
    }

    private static String getUsernameByUserId(int userId) {
        String query = "SELECT Username FROM User WHERE id = ?";

        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, userId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("Username");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // ===== Console Menu Methods =====

    public static void addEmployeeToStore(Scanner scanner) {
        System.out.print("Enter the user ID of the employee: ");
        int userId = scanner.nextInt();
        System.out.print("Enter the store ID: ");
        int storeId = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter the username of the employee: ");
        String name = scanner.nextLine();

        String query = "INSERT INTO Employee (User_id, Store_id, Username) VALUES (?, ?, ?)";
        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, userId);
            statement.setInt(2, storeId);
            statement.setString(3, name);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("\n✅ Employee added to store successfully!");
            } else {
                System.out.println("\n❌ Failed to add employee to store.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to add employee to store.");
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void updateEmployeeInStore(Scanner scanner) {
        System.out.print("Enter the employee ID: ");
        int employeeId = scanner.nextInt();
        System.out.print("Enter the new store ID: ");
        int newStoreId = scanner.nextInt();
        scanner.nextLine();
        System.out.print("Enter the new username of the Employee: ");
        String name = scanner.nextLine();

        String query = "UPDATE Employee SET Store_id = ?, Username = ? WHERE id = ?";
        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, newStoreId);
            statement.setString(2, name);
            statement.setInt(3, employeeId);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("\n✅ Employee updated successfully!");
            } else {
                System.out.println("\n❌ No employee found with the given ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to update employee in store.");
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void deleteEmployeeFromStore(Scanner scanner) {
        System.out.print("Enter the employee ID: ");
        int employeeId = scanner.nextInt();

        String query = "DELETE FROM Employee WHERE id = ?";
        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, employeeId);
            int rowsAffected = statement.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("\n✅ Employee deleted from store successfully!");
            } else {
                System.out.println("\n❌ No employee found with the given ID.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to delete employee from store.");
        }
        StoreService.adminStoreManagerMenu(scanner);
    }

    public static void showEmployeesInStore(Scanner scanner) {
        System.out.print("Enter the store ID: ");
        int storeId = scanner.nextInt();

        String query = "SELECT e.id, e.Username, u.Email FROM Employee e JOIN User u ON e.User_id = u.id WHERE e.Store_id = ?";
        try (Connection conn = MainRepository.createConnection();
             PreparedStatement statement = conn.prepareStatement(query)) {

            statement.setInt(1, storeId);
            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    System.out.println("\n📋 Employees in Store " + storeId + ":");
                    do {
                        long employeeId = resultSet.getLong("id");
                        String username = resultSet.getString("Username");
                        String email = resultSet.getString("Email");
                        System.out.println("  ID: " + employeeId + " | Username: " + username + " | Email: " + email);
                    } while (resultSet.next());
                } else {
                    System.out.println("\n❌ No employees found in the store.");
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("\n❌ SQL Error: Unable to retrieve employees from store.");
        }
        StoreService.adminStoreManagerMenu(scanner);
    }
}