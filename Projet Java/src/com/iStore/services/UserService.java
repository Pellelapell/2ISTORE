package com.iStore.services;

import com.iStore.models.User;
import com.iStore.models.SessionManager;
import com.iStore.repositories.ItemRepository;
import com.iStore.repositories.UserRepository;
import com.iStore.repositories.WhitelistRepository;

import java.util.Scanner;


public class UserService {

    public static void registerUser(Scanner scanner) {
        System.out.println("\nRegister a new user:");

        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();
        System.out.print("Enter your pseudo: ");
        String pseudo = scanner.nextLine();
        System.out.print("Enter your role: ");
        String role = scanner.nextLine();


        if (UserRepository.isEmailTaken(email) && WhitelistRepository.isEmailWhitelisted(email)) {
            System.out.println("\n❌ This email is already registered.");
        } else {

            User user = new User(email, pseudo, password, role);

            user.setEmail(email);
            user.setPseudo(pseudo);
            user.setPasswordHash(password);
            user.setRole(role);

            UserRepository.createUser(user);
            System.out.println("\n✅ Registration successful!");
        }
    }

    public static void loginUser(Scanner scanner) {
        System.out.println("\nLogin:");

        System.out.print("Enter your email: ");
        String email = scanner.nextLine();
        System.out.print("Enter your password: ");
        String password = scanner.nextLine();

        if (UserRepository.loginUser(email, password)) {
            String role = SessionManager.getCurrentUserRole();
            if ("ADMIN".equals(role)) {
                showAdminMenu(scanner);
            } else {
                showUserMenu(scanner);
            }
        } else {
            System.out.println("\n❌ Invalid email or password!");
        }
    }


    public static void showAdminMenu(Scanner scanner) {
        System.out.println("\nAdmin Menu:");
        System.out.println("\n1. Manage Users");
        System.out.println("2. Manage Store");
        System.out.println("3. Logout");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                userManagerMenu(scanner);
                break;
            case 2:
                StoreService.adminStoreManagerMenu(scanner);
                break;
            case 3:
                SessionManager.clearSession();
                System.out.println("\nYou have been logged out.");
                MenuService.homeMenu(scanner);
            default:
                System.out.println("\nInvalid choice. Try again.");
                showAdminMenu(scanner);
                break;
        }
    }

    public static void showUserMenu(Scanner scanner) {
        System.out.println("\nUser Menu:");
        System.out.println("\n1. View Store");
        System.out.println("2. Manage your account");
        System.out.println("3. Logout");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                StoreService.userStoreMenu(scanner);
                break;
            case 2:
                userAccountMenu(scanner);
                break;
            case 3:
                SessionManager.clearSession();
                System.out.println("\nYou have been logged out.");
                MenuService.homeMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                showUserMenu(scanner);
                break;
        }
    }

    public static void userAccountMenu(Scanner scanner) {
        System.out.println("\nAccount Menu:");
        System.out.println("\n1. Modify your password");
        System.out.println("2. Delete your account");
        System.out.println("3. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                UserRepository.changeUserPassword(scanner);
                break;
            case 2:
                UserRepository.deleteUser(SessionManager.getCurrentUserId());
                break;
            case 3:
                showUserMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                userAccountMenu(scanner);
                break;
        }
    }

    public static void  userManagerMenu(Scanner scanner) {
        System.out.println("\nUser Management Menu:");
        System.out.println("\n1. Whitelist Manager");
        System.out.println("2. Update a user");
        System.out.println("3. Delete a user");
        System.out.println("4. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                whitelistManagerMenu(scanner);
                break;
            case 2:
                UserRepository.updateUserByAdmin(scanner);
                break;
            case 3:
                UserRepository.deleteUserByAdmin(scanner);
                break;
            case 4:
                showAdminMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                userManagerMenu(scanner);
                break;
        }
    }

    public static void whitelistManagerMenu(Scanner scanner) {
        System.out.println("\nWhitelist Manager Menu:");
        System.out.println("\n1. Add an email to the whitelist");
        System.out.println("2. Update an email in the whitelist");
        System.out.println("3. Delete an email from the whitelist");
        System.out.println("4. Show whitelist");
        System.out.println("5. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                WhitelistRepository.addEmailToWhitelist(scanner);
                break;
            case 2:
                WhitelistRepository.updateWhitelistEmail(scanner);
                break;
            case 3:
                WhitelistRepository.deleteWhitelistEmail(scanner);
                break;
            case 4:
                WhitelistRepository.showWhitelist(scanner);
                break;
            case 5:
                userManagerMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                whitelistManagerMenu(scanner);
                break;
        }
    }
}
