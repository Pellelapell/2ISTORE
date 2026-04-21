package com.iStore.ui;

import com.iStore.models.Inventory;
import com.iStore.models.Store;
import com.iStore.repositories.InventoryRepository;
import com.iStore.repositories.StoreRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame pour gérer les inventaires
 */
public class InventoryManagementFrame extends JFrame {
    private JTable inventoryTable;
    private DefaultTableModel tableModel;
    private JButton addInventoryBtn;
    private JButton deleteInventoryBtn;
    private JButton backBtn;
    private JLabel messageLabel;
    private JComboBox<Store> storeComboBox;

    public InventoryManagementFrame() {
        setTitle("iStore - Inventory Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Top Panel - Store Selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Store:"));

        List<Store> stores = StoreRepository.readStores();
        Store[] storeArray = stores.toArray(new Store[0]);
        storeComboBox = new JComboBox<>(storeArray);
        storeComboBox.addActionListener(e -> loadInventories());
        topPanel.add(storeComboBox);

        panel.add(topPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Store ID", "Store Name", "Inventory Name"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        inventoryTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(inventoryTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addInventoryBtn = new JButton("Add Inventory");
        addInventoryBtn.addActionListener(e -> addInventory());
        buttonPanel.add(addInventoryBtn);

        deleteInventoryBtn = new JButton("Delete Inventory");
        deleteInventoryBtn.setBackground(new Color(204, 0, 0));
        deleteInventoryBtn.setForeground(Color.WHITE);
        deleteInventoryBtn.addActionListener(e -> deleteInventory());
        buttonPanel.add(deleteInventoryBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadInventories();
        setVisible(true);
    }

    private void loadInventories() {
        tableModel.setRowCount(0);
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            messageLabel.setForeground(Color.ORANGE);
            messageLabel.setText("⚠️ No stores available. Create a store first!");
            return;
        }

        List<Inventory> inventories = InventoryRepository.readInventories();
        for (Inventory inv : inventories) {
            if (inv.getStoreId() == selectedStore.getId()) {
                tableModel.addRow(new Object[]{
                        inv.getId(),
                        inv.getStoreId(),
                        selectedStore.getName(),
                        inv.getName()
                });
            }
        }

        if (tableModel.getRowCount() == 0) {
            messageLabel.setForeground(Color.ORANGE);
            messageLabel.setText("⚠️ No inventories for this store. Add one!");
        } else {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ " + tableModel.getRowCount() + " inventory/ies loaded!");
        }
    }

    private void addInventory() {
        Store selectedStore = (Store) storeComboBox.getSelectedItem();
        if (selectedStore == null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select a store first!");
            return;
        }

        String inventoryName = JOptionPane.showInputDialog("Enter inventory name:");
        if (inventoryName != null && !inventoryName.isEmpty()) {
            try {
                Inventory inventory = new Inventory(0, inventoryName, selectedStore.getId());
                InventoryRepository.createInventory(inventory);

                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("✅ Inventory added successfully!");
                loadInventories();
            } catch (Exception ex) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Error adding inventory: " + ex.getMessage());
            }
        }
    }

    private void deleteInventory() {
        int row = inventoryTable.getSelectedRow();
        if (row >= 0) {
            int inventoryId = (int) tableModel.getValueAt(row, 0);
            String inventoryName = (String) tableModel.getValueAt(row, 3);

            int confirm = JOptionPane.showConfirmDialog(this,
                    "Delete inventory: " + inventoryName + "?\n(This will delete all items in it!)");
            if (confirm == JOptionPane.YES_OPTION) {
                try {
                    Store selectedStore = (Store) storeComboBox.getSelectedItem();
                    Inventory inventory = new Inventory(inventoryId, inventoryName, selectedStore.getId());
                    InventoryRepository.deleteInventory(inventory);

                    messageLabel.setForeground(Color.GREEN);
                    messageLabel.setText("✅ Inventory deleted successfully!");
                    loadInventories();
                } catch (Exception ex) {
                    messageLabel.setForeground(Color.RED);
                    messageLabel.setText("❌ Error deleting inventory: " + ex.getMessage());
                }
            }
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an inventory to delete.");
        }
    }
}