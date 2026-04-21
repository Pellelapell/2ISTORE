package com.iStore.ui;

import com.iStore.models.Employee;
import com.iStore.models.SessionManager;
import com.iStore.models.Store;
import com.iStore.repositories.EmployeeRepository;
import com.iStore.repositories.StoreRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame pour afficher les magasins assignés à un employé
 */
public class EmployeeStoresFrame extends JFrame {
    private JTable storesTable;
    private DefaultTableModel tableModel;
    private JButton viewStoreBtn;
    private JButton backBtn;
    private JLabel messageLabel;

    public EmployeeStoresFrame() {
        setTitle("iStore - My Stores");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("My Assigned Stores");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"Store ID", "Store Name"}, 0);
        storesTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(storesTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        viewStoreBtn = new JButton("View Store Items");
        viewStoreBtn.addActionListener(e -> viewStoreItems());
        buttonPanel.add(viewStoreBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadEmployeeStores();
        setVisible(true);
    }

    private void loadEmployeeStores() {
        tableModel.setRowCount(0);
        int currentUserId = SessionManager.getCurrentUserId();

        List<Employee> employees = EmployeeRepository.readEmployees();
        List<Store> allStores = StoreRepository.readStores();

        for (Employee emp : employees) {
            if (emp.getUserId() == currentUserId) {
                for (Store store : allStores) {
                    if (store.getId() == emp.getStoreId()) {
                        tableModel.addRow(new Object[]{store.getId(), store.getName()});
                    }
                }
            }
        }

        if (tableModel.getRowCount() == 0) {
            messageLabel.setForeground(Color.ORANGE);
            messageLabel.setText("⚠️ You are not assigned to any store yet.");
        }
    }

    private void viewStoreItems() {
        int row = storesTable.getSelectedRow();
        if (row >= 0) {
            new StoreViewFrame();
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select a store.");
        }
    }
}