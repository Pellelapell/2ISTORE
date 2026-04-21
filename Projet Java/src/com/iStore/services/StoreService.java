package com.iStore.services;

import com.iStore.repositories.EmployeeRepository;
import com.iStore.repositories.ItemRepository;
import com.iStore.repositories.StoreRepository;
import com.iStore.repositories.UserRepository;

import java.util.Scanner;

public class StoreService {

    public static void userStoreMenu(Scanner scanner){

        System.out.println("\nWelcome to the store! Please choose an option:");

        System.out.println("\n1. View products");
        System.out.println("2. Manage stock");
        System.out.println("3. View Co-workers");
        System.out.println("4. Leave");

        int choice = scanner.nextInt();

        switch(choice){
            case 1:
                ItemRepository.displayStoreItems(scanner);
                break;
            case 2:
                InventoryService.updateItemStock(scanner);
                break;
            case 3:
                StoreRepository.displayStoreEmployees(scanner);
                break;
            case 4:
                UserService.showUserMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice! Try again.");
                userStoreMenu(scanner);
                break;
        }

    }

    public static void adminStoreManagerMenu(Scanner scanner) {
        System.out.println("\nStore Management Menu:");
        System.out.println("\n1. Create a store");
        System.out.println("2. Update a store");
        System.out.println("3. Delete a store");
        System.out.println("4. Show stores");
        System.out.println("5. Item Store Management");
        System.out.println("6. Employee Store Management");
        System.out.println("7. Inventory Store Management");
        System.out.println("8. Go back");
        System.out.print("Choose an option: ");

        int choice = scanner.nextInt();
        switch (choice) {
            case 1:
                StoreRepository.createStore(scanner);
                break;
            case 2:
                StoreRepository.updateStore(scanner);
                break;
            case 3:
                StoreRepository.deleteStore(scanner);
                break;
            case 4:
                StoreRepository.showStores(scanner);
                break;
            case 5:
                itemManagerMenu(scanner);
                break;
            case 6:
                employeeStoreManagerMenu(scanner);
                break;
            case 7:
                InventoryService.InventoryManagerMenu(scanner);
                break;
            case 8:
                UserService.showAdminMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                adminStoreManagerMenu(scanner);
                break;
        }


    }

    public static void itemManagerMenu(Scanner scanner) {
        System.out.println("\nItem Store Management Menu:");
        System.out.println("\n1. Add an item to the store");
        System.out.println("2. Update an item in the store");
        System.out.println("3. Delete an item from the store");
        System.out.println("4. Show items in a store");
        System.out.println("5. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                ItemRepository.addItemToInventory(scanner);
                break;
            case 2:
                ItemRepository.updateItemInInventory(scanner);
                break;
            case 3:
                ItemRepository.deleteItemFromInventory(scanner);
                break;
            case 4:
                ItemRepository.showItemsInInventory(scanner);
                break;
            case 5:
                adminStoreManagerMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                itemManagerMenu(scanner);
                break;
        }
    }

    public static void employeeStoreManagerMenu(Scanner scanner) {
        System.out.println("\nEmployee Store Management Menu:");
        System.out.println("\n1. Add an employee to the store");
        System.out.println("2. Update an employee in the store");
        System.out.println("3. Delete an employee from the store");
        System.out.println("4. Show employees in a store");
        System.out.println("5. Go back");
        System.out.print("Choose an option: ");
        int choice = scanner.nextInt();

        switch (choice) {
            case 1:
                EmployeeRepository.addEmployeeToStore(scanner);
                break;
            case 2:
                EmployeeRepository.updateEmployeeInStore(scanner);
                break;
            case 3:
                EmployeeRepository.deleteEmployeeFromStore(scanner);
                break;
            case 4:
                EmployeeRepository.showEmployeesInStore(scanner);
                break;
            case 5:
                adminStoreManagerMenu(scanner);
                break;
            default:
                System.out.println("\nInvalid choice. Try again.");
                employeeStoreManagerMenu(scanner);
                break;
        }
    }
}
