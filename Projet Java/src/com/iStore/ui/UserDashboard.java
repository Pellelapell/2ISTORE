package com.iStore.ui;

import com.iStore.models.SessionManager;
import com.iStore.repositories.ItemRepository;
import com.iStore.repositories.StoreRepository;
import com.iStore.repositories.EmployeeRepository;

import javax.swing.*;
import java.awt.*;

public class UserDashboard extends JFrame {
    private JLabel welcomeLabel;
    private JButton viewStoreBtn;
    private JButton accountBtn;
    private JButton stockManagementBtn;
    private JButton searchUserBtn;
    private JButton myStoresBtn;
    private JButton logoutBtn;

    public UserDashboard() {
        setTitle("iStore - User Dashboard");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 450);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Welcome
        welcomeLabel = new JLabel("Welcome, " + SessionManager.getCurrentUserEmail());
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 18));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(welcomeLabel, gbc);

        // View Store
        viewStoreBtn = new JButton("Browse Store");
        viewStoreBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        viewStoreBtn.setPreferredSize(new Dimension(200, 50));
        viewStoreBtn.addActionListener(e -> browseStore());
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(viewStoreBtn, gbc);

        // Account Management
        accountBtn = new JButton("My Account");
        accountBtn.setFont(new Font("Arial", Font.PLAIN, 14));
        accountBtn.setPreferredSize(new Dimension(200, 50));
        accountBtn.addActionListener(e -> manageAccount());
        gbc.gridx = 1;
        panel.add(accountBtn, gbc);

        // Stock Management (si employé)
        if ("EMPLOYEE".equals(SessionManager.getCurrentUserRole())) {
            stockManagementBtn = new JButton("Manage Stock");
            stockManagementBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            stockManagementBtn.setPreferredSize(new Dimension(200, 50));
            stockManagementBtn.addActionListener(e -> openStockManagement());
            gbc.gridx = 0;
            gbc.gridy = 2;
            panel.add(stockManagementBtn, gbc);

            myStoresBtn = new JButton("My Stores");
            myStoresBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            myStoresBtn.setPreferredSize(new Dimension(200, 50));
            myStoresBtn.addActionListener(e -> openMyStores());
            gbc.gridx = 1;
            gbc.gridy = 2;
            panel.add(myStoresBtn, gbc);

            // Search User
            searchUserBtn = new JButton("Search User Profile");
            searchUserBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            searchUserBtn.setPreferredSize(new Dimension(200, 50));
            searchUserBtn.addActionListener(e -> searchUserProfile());
            gbc.gridx = 0;
            gbc.gridy = 3;
            gbc.gridwidth = 1;
            panel.add(searchUserBtn, gbc);

            // Logout
            logoutBtn = new JButton("Logout");
            logoutBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            logoutBtn.setPreferredSize(new Dimension(200, 50));
            logoutBtn.setBackground(new Color(204, 0, 0));
            logoutBtn.setForeground(Color.WHITE);
            logoutBtn.addActionListener(e -> logout());
            gbc.gridx = 1;
            gbc.gridy = 3;
            panel.add(logoutBtn, gbc);
        } else {
            // Search User
            searchUserBtn = new JButton("Search User Profile");
            searchUserBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            searchUserBtn.setPreferredSize(new Dimension(200, 50));
            searchUserBtn.addActionListener(e -> searchUserProfile());
            gbc.gridx = 0;
            gbc.gridy = 2;
            gbc.gridwidth = 1;
            panel.add(searchUserBtn, gbc);

            // Logout
            logoutBtn = new JButton("Logout");
            logoutBtn.setFont(new Font("Arial", Font.PLAIN, 14));
            logoutBtn.setPreferredSize(new Dimension(200, 50));
            logoutBtn.setBackground(new Color(204, 0, 0));
            logoutBtn.setForeground(Color.WHITE);
            logoutBtn.addActionListener(e -> logout());
            gbc.gridx = 1;
            gbc.gridy = 2;
            gbc.gridwidth = 1;
            panel.add(logoutBtn, gbc);
        }

        add(panel);
        setVisible(true);
    }

    private void browseStore() {
        new StoreViewFrame();
    }

    private void manageAccount() {
        new AccountManagementFrame();
    }

    private void openStockManagement() {
        new StockManagementFrame();
    }

    private void openMyStores() {
        new EmployeeStoresFrame();
    }

    private void searchUserProfile() {
        String email = JOptionPane.showInputDialog("Enter user email to view profile:");
        if (email != null && !email.isEmpty()) {
            new UserSearchFrame(email);
        }
    }

    private void logout() {
        SessionManager.clearSession();
        dispose();
        new LoginFrame();
    }
}