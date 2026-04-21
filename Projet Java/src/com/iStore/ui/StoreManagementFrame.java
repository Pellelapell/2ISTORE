package com.iStore.ui;

import com.iStore.models.Store;
import com.iStore.repositories.StoreRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame pour gérer les magasins (Stores)
 */
public class StoreManagementFrame extends JFrame {
    private JTable storeTable;
    private DefaultTableModel tableModel;
    private JButton addStoreBtn;
    private JButton deleteStoreBtn;
    private JButton manageInventoryBtn;
    private JButton backBtn;
    private JLabel messageLabel;

    public StoreManagementFrame() {
        setTitle("iStore - Store Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(700, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Store Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Store Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        storeTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(storeTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addStoreBtn = new JButton("Add Store");
        addStoreBtn.setBackground(new Color(0, 153, 0));
        addStoreBtn.setForeground(Color.WHITE);
        addStoreBtn.addActionListener(e -> addStore());
        buttonPanel.add(addStoreBtn);

        manageInventoryBtn = new JButton("Manage Inventories");
        manageInventoryBtn.addActionListener(e -> manageInventory());
        buttonPanel.add(manageInventoryBtn);

        deleteStoreBtn = new JButton("Delete Store");
        deleteStoreBtn.setBackground(new Color(204, 0, 0));
        deleteStoreBtn.setForeground(Color.WHITE);
        deleteStoreBtn.addActionListener(e -> deleteStore());
        buttonPanel.add(deleteStoreBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadStores();
        setVisible(true);
    }

    private void loadStores() {
        tableModel.setRowCount(0);
        List<Store> stores = StoreRepository.readStores();

        for (Store store : stores) {
            tableModel.addRow(new Object[]{store.getId(), store.getName()});
        }

        if (stores.isEmpty()) {
            messageLabel.setForeground(Color.ORANGE);
            messageLabel.setText("⚠️ No stores found. Create one to get started!");
        } else {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ " + stores.size() + " store(s) loaded!");
        }
    }

    private void addStore() {
        String storeName = JOptionPane.showInputDialog("Enter store name:");

        if (storeName != null && !storeName.isEmpty()) {
            try {
                Store store = new Store(0, storeName);
                StoreRepository.createStore(store);

                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("✅ Store created successfully!");
                loadStores();
            } catch (Exception ex) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Error creating store: " + ex.getMessage());
            }
        }
    }

    private void manageInventory() {
        int row = storeTable.getSelectedRow();
        if (row >= 0) {
            new InventoryManagementFrame();
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select a store first!");
        }
    }

    private void deleteStore() {
        int row = storeTable.getSelectedRow();
        if (row >= 0) {
            int storeId = (int) tableModel.getValueAt(row, 0);
            String storeName = (String) tableModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete store: " + storeName + "?\n(This will delete all inventories and items!)");
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Store store = new Store(storeId, storeName);
                    StoreRepository.deleteStore(store);

                    messageLabel.setForeground(Color.GREEN);
                    messageLabel.setText("✅ Store deleted successfully!");
                    loadStores();
                } catch (Exception ex) {
                    messageLabel.setForeground(Color.RED);
                    messageLabel.setText("❌ Error deleting store: " + ex.getMessage());
                }
            }
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select a store to delete.");
        }
    }
}