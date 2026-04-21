package com.iStore.services;

import java.util.Scanner;

public class MenuService {


    public static void homeMenu(Scanner scanner) {

        System.out.println("\nWelcome! Please choose an option:");
        System.out.println("\n1. Register");
        System.out.println("2. Login");
        System.out.println("3. Leave");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        scanner.nextLine();

        switch (choice) {
            case 1:
                UserService.registerUser(scanner);
                break;
            case 2:
                UserService.loginUser(scanner);
                break;
            case 3:
                System.out.println("\nGoodbye!");
                System.exit(0);
                break;
            default:
                System.out.println("\nInvalid choice! Try again.");
                homeMenu(scanner);
                break;
        }
    }
}

