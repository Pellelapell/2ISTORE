package com.iStore.repositories;
import  com.iStore.models.Whitelist;
import  com.iStore.models.User;
import  com.iStore.models.SessionManager;
import com.iStore.services.UserService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public class WhitelistRepository {

    public static void addWhitelist(User user) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "INSERT INTO whitelist (email) VALUES (?)";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, user.getEmail());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to add email to whitelist");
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

    public static List<Whitelist> readWhitelist() {

        Connection conn = MainRepository.createConnection();
        List<Whitelist> whitelist = new ArrayList<>();

        try {
            ResultSet result = conn.createStatement().executeQuery("SELECT * FROM whitelist");
            while (result.next()) {
                whitelist.add(new Whitelist(
                        result.getString("email"),
                        result.getInt("id")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to read whitelist");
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
        return whitelist;
    }

    public static void updateWhitelist(Whitelist whitelist) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "UPDATE whitelist SET email = ? WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, whitelist.getEmail());
            statement.setInt(2, whitelist.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to update whitelist");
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

    public static void deleteWhitelist(Whitelist whitelist) {

        Connection conn = MainRepository.createConnection();

        try {
            String query = "DELETE FROM whitelist WHERE id = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setInt(1, whitelist.getId());
            statement.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            System.out.println("ERROR SQL: unable to delete whitelist");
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

    public static void addEmailToWhitelist(Scanner scanner) {

        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to add an email to the whitelist.");
            UserService.whitelistManagerMenu(scanner);
            return;
        }

        System.out.print("Enter the email to add to the whitelist: ");
        String email = scanner.nextLine();

        Connection conn = MainRepository.createConnection();

        try {
            String checkQuery = "SELECT * FROM Whitelist WHERE Email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, email);
            ResultSet resultSet = checkStmt.executeQuery();

            if (resultSet.next()) {
                System.out.println("⚠️ This email is already in the whitelist.");
                return;
            }

            String insertQuery = "INSERT INTO Whitelist (Email) VALUES (?)";
            PreparedStatement insertStmt = conn.prepareStatement(insertQuery);
            insertStmt.setString(1, email);
            int rowsInserted = insertStmt.executeUpdate();

            if (rowsInserted > 0) {
                System.out.println("\n✅ Email successfully added to the whitelist!");
            } else {
                System.out.println("\n❌ Failed to add email to whitelist.");
                UserService.whitelistManagerMenu(scanner);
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
        UserService.whitelistManagerMenu(scanner);
    }

    public static void updateWhitelistEmail(Scanner scanner) {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to modify the whitelist.");
            UserService.whitelistManagerMenu(scanner);
            return;
        }

        System.out.print("Enter the email to modify: ");
        String oldEmail = scanner.nextLine();

        Connection conn = MainRepository.createConnection();

        try {
            String checkQuery = "SELECT * FROM Whitelist WHERE Email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, oldEmail);
            ResultSet resultSet = checkStmt.executeQuery();

            if (!resultSet.next()) {
                System.out.println("\n❌ Email not found in the whitelist.");
                UserService.whitelistManagerMenu(scanner);
                return;
            }

            System.out.print("Enter the new email: ");
            String newEmail = scanner.nextLine();

            String duplicateCheckQuery = "SELECT * FROM Whitelist WHERE Email = ?";
            PreparedStatement duplicateCheckStmt = conn.prepareStatement(duplicateCheckQuery);
            duplicateCheckStmt.setString(1, newEmail);
            ResultSet duplicateResult = duplicateCheckStmt.executeQuery();

            if (duplicateResult.next()) {
                System.out.println("\n❌ The new email is already in the whitelist.");
                UserService.whitelistManagerMenu(scanner);
                return;
            }

            String updateQuery = "UPDATE Whitelist SET Email = ? WHERE Email = ?";
            PreparedStatement updateStmt = conn.prepareStatement(updateQuery);
            updateStmt.setString(1, newEmail);
            updateStmt.setString(2, oldEmail);

            int rowsUpdated = updateStmt.executeUpdate();

            if (rowsUpdated > 0) {
                System.out.println("\n✅ Whitelist email updated successfully!");
            } else {
                System.out.println("\n❌ Failed to update the email.");
                UserService.whitelistManagerMenu(scanner);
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
        UserService.whitelistManagerMenu(scanner);
    }

    public static void deleteWhitelistEmail(Scanner scanner) {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to delete from the whitelist.");
            UserService.whitelistManagerMenu(scanner);
            return;
        }

        System.out.print("Enter the email to delete from whitelist: ");
        String emailToDelete = scanner.nextLine();

        Connection conn = MainRepository.createConnection();

        try {

            String checkQuery = "SELECT * FROM Whitelist WHERE Email = ?";
            PreparedStatement checkStmt = conn.prepareStatement(checkQuery);
            checkStmt.setString(1, emailToDelete);
            ResultSet resultSet = checkStmt.executeQuery();

            if (!resultSet.next()) {
                System.out.println("\n❌ Email not found in the whitelist.");
                UserService.whitelistManagerMenu(scanner);
                return;
            }

            String deleteQuery = "DELETE FROM Whitelist WHERE Email = ?";
            PreparedStatement deleteStmt = conn.prepareStatement(deleteQuery);
            deleteStmt.setString(1, emailToDelete);

            int rowsDeleted = deleteStmt.executeUpdate();

            if (rowsDeleted > 0) {
                System.out.println("\n✅ Email deleted from the whitelist successfully!");
            } else {
                System.out.println("\n❌ Failed to delete the email.");
                UserService.whitelistManagerMenu(scanner);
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
        UserService.whitelistManagerMenu(scanner);
    }

    public static void showWhitelist(Scanner scanner) {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            System.out.println("\n❌ You do not have permission to view the whitelist.");
            UserService.whitelistManagerMenu(scanner);
            return;
        }

        Connection conn = MainRepository.createConnection();

        try {

            String query = "SELECT * FROM Whitelist";
            PreparedStatement statement = conn.prepareStatement(query);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                System.out.println("Emails in the Whitelist:");
                do {
                    String email = resultSet.getString("Email");
                    System.out.println("- " + email);
                } while (resultSet.next());
            } else {
                System.out.println("\n❌ No emails found in the whitelist.");
                UserService.whitelistManagerMenu(scanner);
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
        UserService.whitelistManagerMenu(scanner);
    }

    public static boolean isEmailWhitelisted(String email) {
        Connection conn = MainRepository.createConnection();

        try {
            String query = "SELECT * FROM Whitelist WHERE Email = ?";
            PreparedStatement statement = conn.prepareStatement(query);
            statement.setString(1, email);
            ResultSet resultSet = statement.executeQuery();

            if (resultSet.next()) {
                return true;
            } else {
                return false;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        } finally {
            try {
                if (conn != null) conn.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }
}
