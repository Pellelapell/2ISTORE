package com.iStore.repositories;

import com.iStore.models.User;
import com.iStore.models.SessionManager;
import com.iStore.services.UserService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/**
 * Repository pour la gestion des utilisateurs dans la base de données.
 * Fournit les opérations CRUD pour les utilisateurs et la gestion des sessions.
 */
public class UserRepository {

    public static void createUser(User user) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "INSERT INTO User (email, username, password, role) VALUES (?, ?, ?, ?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getPseudo());
            statement.setString(3, hashSimple(user.getPasswordHash()));
            statement.setString(4, user.getRole());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to create user");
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

    public static List<User> readUsers() {
        Connection conn = MainRepository.createConnection();
        List<User> users = new ArrayList<>();

        try {
            ResultSet result = conn.createStatement().executeQuery("SELECT * FROM User");
            while (result.next()) {
                String role = result.getString("Role");
                System.out.println("DEBUG: User found - Email: " + result.getString("Email") +
                        ", Role: " + role + ", Type: " + (role != null ? role.getClass().getName() : "null"));

                users.add(new User(
                        result.getInt("id"),
                        result.getString("Email"),
                        result.getString("Username"),
                        result.getString("Password"),
                        role
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read users");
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

        System.out.println("DEBUG: Total users loaded: " + users.size());
        for (User u : users) {
            System.out.println("  - " + u.getEmail() + " Role: " + u.getRole());
        }

        return users;
    }

    public static void updateUser(User user) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "UPDATE User SET email = ?, username = ?, password = ?, role = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, user.getEmail());
            statement.setString(2, user.getPseudo());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            statement.setInt(5, user.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update user");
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

    public static void deleteUser(int id) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "DELETE FROM User WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete user");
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

    public static boolean isEmailTaken(String email) {
        Connection conn = MainRepository.createConnection();

        try {
            String query = "SELECT * FROM User WHERE email = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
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
        return false;
    }

    public static boolean loginUser(String email, String password) {
        Connection conn = MainRepository.createConnection();

        try {
            String query = "SELECT id, email, password, role FROM User WHERE email = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                String storedPassword = resultSet.getString("password");
                String role = resultSet.getString("role");
                int id = resultSet.getInt("id");


                if (hashSimple(password).equals(storedPassword)) {
                    System.out.println("\n✅ Login successful!");
                    SessionManager.setCurrentUser(email, role, id);
                    return true;
                }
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
        return false;
    }

    public static void changeUserPassword(Scanner scanner) {
        String userEmail = SessionManager.getCurrentUserEmail();
        Connection conn = MainRepository.createConnection();

        try {
            String query = "SELECT id, password FROM User WHERE email = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, userEmail);
            ResultSet resultSet = statement.executeQuery();

            if (!resultSet.next()) {
                System.out.println("\n❌ User not found.");
                UserService.userAccountMenu(scanner);
                return;
            }

            int userId = resultSet.getInt("id");
            String storedPassword = resultSet.getString("password");

            System.out.print("Enter your current password: ");
            String oldPassword = scanner.nextLine();

            if (!storedPassword.equals(hashSimple(oldPassword))) {
                System.out.println("\n❌ Incorrect current password!");
                UserService.userAccountMenu(scanner);
                return;
            }

            System.out.print("Enter your new password: ");
            String newPassword = scanner.nextLine();

            if (newPassword.isEmpty()) {
                System.out.println("\n❌ New password cannot be empty!");
                UserService.userAccountMenu(scanner);
                return;
            }

            String updateQuery = "UPDATE User SET password = ? WHERE id = ?";
            PreparedStatement updateStatement = conn.prepareStatement(updateQuery);
            updateStatement.setString(1, newPassword);
            updateStatement.setInt(2, userId);

            int rowsUpdated = updateStatement.executeUpdate();
            if (rowsUpdated > 0) {
                System.out.println("\n✅ Password updated successfully!");
            } else {
                System.out.println("\n❌ Failed to update password.");
                UserService.userAccountMenu(scanner);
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
        UserService.userAccountMenu(scanner);
    }

    public static void updateUserByAdmin(Scanner scanner) {

        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to update a user.");
            return;
        }

        System.out.print("Enter the User ID to modify: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        Connection conn = MainRepository.createConnection();

        try {

            String checkQuery = "SELECT * FROM User WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, userId);
            ResultSet resultSet = checkStmt.executeQuery();

            if (!resultSet.next()) {
                System.out.println("\n❌ User not found.");
                UserService.userManagerMenu(scanner);
                return;
            }


            System.out.print("Enter new email (or press Enter to keep current): ");
            String newEmail = scanner.nextLine();
            if (newEmail.isEmpty()) {
                newEmail = resultSet.getString("Email");
            }

            System.out.print("Enter new username (or press Enter to keep current): ");
            String newUsername = scanner.nextLine();
            if (newUsername.isEmpty()) {
                newUsername = resultSet.getString("Username");
            }

            System.out.print("Enter new role (admin/user) (or press Enter to keep current): ");
            String newRole = scanner.nextLine();
            if (newRole.isEmpty()) {
                newRole = resultSet.getString("Role");
            }


            String updateQuery = "UPDATE User SET Email = ?, Username = ?, Role = ? WHERE id = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setString(1, newEmail);
            updateStmt.setString(2, newUsername);
            updateStmt.setString(3, newRole);
            updateStmt.setInt(4, userId);

            int rowsUpdated = updateStmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("\n✅ User updated successfully!");
            } else {
                System.out.println("\n❌ Failed to update user.");
                UserService.userManagerMenu(scanner);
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
        UserService.userManagerMenu(scanner);
    }

    public static void deleteUserByAdmin(Scanner scanner) {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to delete a user.");
            UserService.userManagerMenu(scanner);
            return;
        }

        System.out.print("Enter the User ID to delete: ");
        int userId = scanner.nextInt();
        scanner.nextLine();

        Connection conn = MainRepository.createConnection();

        try {

            String checkQuery = "SELECT * FROM User WHERE id = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setInt(1, userId);
            ResultSet resultSet = checkStmt.executeQuery();

            if (!resultSet.next()) {
                System.out.println("\n❌ User not found.");
                UserService.userManagerMenu(scanner);
                return;
            }

            String currentUserEmail = SessionManager.getCurrentUserEmail();
            if (resultSet.getString("Email").equals(currentUserEmail)) {
                System.out.println("\n❌ You cannot delete yourself.");
                UserService.userManagerMenu(scanner);
                return;
            }

            String deleteQuery = "DELETE FROM User WHERE id = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
            deleteStmt.setInt(1, userId);

            int rowsDeleted = deleteStmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("\n✅ User deleted successfully!");
            } else {
                System.out.println("\n❌ Failed to delete user.");
                UserService.userManagerMenu(scanner);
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
        UserService.userManagerMenu(scanner);
    }
    private static String hashSimple(String password) {
        try {
            java.security.MessageDigest md = java.security.MessageDigest.getInstance("SHA-256");
            byte[] hash = md.digest(password.getBytes());
            return java.util.Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            return password;
        }
    }
}