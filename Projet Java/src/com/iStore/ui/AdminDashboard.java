package com.iStore.ui;

import com.iStore.models.SessionManager;
import com.iStore.repositories.ItemRepository;
import com.iStore.repositories.StoreRepository;

import javax.swing.*;
import java.awt.*;

public class AdminDashboard extends JFrame {
    private JLabel welcomeLabel;
    private JButton userManagementBtn;
    private JButton storeManagementBtn;
    private JButton inventoryManagementBtn;
    private JButton whitelistManagementBtn;
    private JButton employeeManagementBtn;
    private JButton stockManagementBtn;
    private JButton logoutBtn;

    public AdminDashboard() {
        setTitle("iStore - Admin Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Welcome
        welcomeLabel = new JLabel("Welcome, Admin " + SessionManager.getCurrentUserEmail());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);

        // User Management
        userManagementBtn = new JButton("Manage Users");
        userManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        userManagementBtn.setPreferredSize(new Dimension(200, 50));
        userManagementBtn.addActionListener(e -> openUserManagement());
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(userManagementBtn, gbc);

        // Store Management
        storeManagementBtn = new JButton("Manage Store");
        storeManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        storeManagementBtn.setPreferredSize(new Dimension(200, 50));
        storeManagementBtn.addActionListener(e -> openStoreManagement());
        gbc.gridx = 1;
        panel.add(storeManagementBtn, gbc);

        // Inventory Management
        inventoryManagementBtn = new JButton("Manage Inventory");
        inventoryManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        inventoryManagementBtn.setPreferredSize(new Dimension(200, 50));
        inventoryManagementBtn.addActionListener(e -> openInventoryManagement());
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(inventoryManagementBtn, gbc);

        // Whitelist Management
        whitelistManagementBtn = new JButton("Manage Whitelist");
        whitelistManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        whitelistManagementBtn.setPreferredSize(new Dimension(200, 50));
        whitelistManagementBtn.addActionListener(e -> openWhitelistManagement());
        gbc.gridx = 1;
        gbc.gridy = 2;
        panel.add(whitelistManagementBtn, gbc);

        // Employee Management
        employeeManagementBtn = new JButton("Manage Employees");
        employeeManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        employeeManagementBtn.setPreferredSize(new Dimension(200, 50));
        employeeManagementBtn.addActionListener(e -> openEmployeeManagement());
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(employeeManagementBtn, gbc);

        // Stock Management
        stockManagementBtn = new JButton("Manage Stock");
        stockManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        stockManagementBtn.setPreferredSize(new Dimension(200, 50));
        stockManagementBtn.addActionListener(e -> openStockManagement());
        gbc.gridx = 1;
        gbc.gridy = 3;
        panel.add(stockManagementBtn, gbc);

        // Logout
        logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        logoutBtn.setPreferredSize(new Dimension(200, 50));
        logoutBtn.setBackground(new Color(204, 0, 0));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.addActionListener(e -> logout());
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(logoutBtn, gbc);

        add(panel);
        setVisible(true);
    }

    private void openUserManagement() {
        new UserManagementFrame();
    }

    private void openStoreManagement() {
        new StoreManagementFrame();
    }

    private void openInventoryManagement() {
        new InventoryManagementFrame();
    }

    private void openWhitelistManagement() {
        new WhitelistManagementFrame();
    }

    private void openEmployeeManagement() {
        new EmployeeManagementFrame();
    }

    private void openStockManagement() {
        new StockManagementFrame();
    }

    private void logout() {
        SessionManager.clearSession();
        dispose();
        new LoginFrame();
    }
}