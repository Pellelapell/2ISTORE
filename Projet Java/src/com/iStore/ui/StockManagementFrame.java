package com.iStore.ui;

import com.iStore.models.Item;
import com.iStore.models.Inventory;
import com.iStore.models.SessionManager;
import com.iStore.repositories.ItemRepository;
import com.iStore.repositories.InventoryRepository;
import com.iStore.repositories.EmployeeRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Frame pour gérer le stock des items
 */
public class StockManagementFrame extends JFrame {
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JButton addItemBtn;
    private JButton increaseStockBtn;
    private JButton decreaseStockBtn;
    private JButton editItemBtn;
    private JButton deleteItemBtn;
    private JButton refreshBtn;
    private JButton backBtn;
    private JLabel messageLabel;
    private JComboBox<Inventory> inventoryComboBox;
    private static final String CURRENCY = "€";

    public StockManagementFrame() {
        setTitle("iStore - Stock Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(1000, 600);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        String currentRole = SessionManager.getCurrentUserRole();
        int currentUserId = SessionManager.getCurrentUserId();
        System.out.println("DEBUG: StockManagementFrame opened - Role: " + currentRole + ", UserId: " + currentUserId);

        // Top Panel - Inventory Selection
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Inventory:"));

        // Récupérer les inventaires disponibles selon le rôle
        List<Inventory> inventories = getAvailableInventories();
        System.out.println("DEBUG: Inventories available - " + inventories.size());

        for (Inventory inv : inventories) {
            System.out.println("  - Inventory ID: " + inv.getId() + ", Name: " + inv.getName() + ", Store_id: " + inv.getStoreId());
        }

        // ⚠️ SÉCURITÉ: Si l'employé n'a rien, bloquer l'accès
        if ("EMPLOYEE".equals(currentRole) && inventories.isEmpty()) {
            messageLabel = new JLabel("❌ ACCESS DENIED - You are not assigned to any store!");
            messageLabel.setForeground(Color.RED);
            messageLabel.setFont(new Font("Arial", Font.BOLD, 14));
            panel.add(messageLabel, BorderLayout.CENTER);
            add(panel);
            setVisible(true);
            System.out.println("DEBUG: Employee blocked - no store assignments");
            return;
        }

        if (inventories.isEmpty()) {
            messageLabel = new JLabel("❌ No inventories found! Create a Store and Inventory first.");
            messageLabel.setForeground(Color.RED);
            panel.add(messageLabel, BorderLayout.CENTER);
            add(panel);
            setVisible(true);
            return;
        }

        Inventory[] inventoryArray = inventories.toArray(new Inventory[0]);
        inventoryComboBox = new JComboBox<>(inventoryArray);
        inventoryComboBox.addActionListener(e -> loadItems());
        topPanel.add(inventoryComboBox);

        panel.add(topPanel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Price (" + CURRENCY + ")", "Stock"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        itemTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(itemTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addItemBtn = new JButton("Add Item");
        addItemBtn.setBackground(new Color(0, 153, 0));
        addItemBtn.setForeground(Color.WHITE);
        addItemBtn.addActionListener(e -> addItem());
        buttonPanel.add(addItemBtn);

        increaseStockBtn = new JButton("Increase Stock (+)");
        increaseStockBtn.setBackground(new Color(0, 153, 0));
        increaseStockBtn.setForeground(Color.WHITE);
        increaseStockBtn.addActionListener(e -> increaseStock());
        buttonPanel.add(increaseStockBtn);

        decreaseStockBtn = new JButton("Decrease Stock (-)");
        decreaseStockBtn.setBackground(new Color(255, 102, 0));
        decreaseStockBtn.setForeground(Color.WHITE);
        decreaseStockBtn.addActionListener(e -> decreaseStock());
        buttonPanel.add(decreaseStockBtn);

        editItemBtn = new JButton("Edit Item");
        editItemBtn.addActionListener(e -> editItem());
        buttonPanel.add(editItemBtn);

        deleteItemBtn = new JButton("Delete Item");
        deleteItemBtn.setBackground(new Color(204, 0, 0));
        deleteItemBtn.setForeground(Color.WHITE);
        deleteItemBtn.addActionListener(e -> deleteItem());
        buttonPanel.add(deleteItemBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.addActionListener(e -> loadItems());
        buttonPanel.add(refreshBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadItems();
        setVisible(true);
    }

    private List<Inventory> getAvailableInventories() {
        String role = SessionManager.getCurrentUserRole();
        int userId = SessionManager.getCurrentUserId();

        System.out.println("DEBUG: getAvailableInventories() - Role: " + role + ", UserId: " + userId);

        if ("ADMIN".equals(role)) {
            System.out.println("DEBUG: ADMIN access - loading ALL inventories");
            List<Inventory> allInv = InventoryRepository.readInventories();
            System.out.println("DEBUG: Admin has access to " + allInv.size() + " inventories");
            return allInv;
        }
        else if ("EMPLOYEE".equals(role)) {
            System.out.println("DEBUG: EMPLOYEE access - checking assignments for User_id: " + userId);
            List<Inventory> empInv = EmployeeRepository.getInventoriesForEmployee(userId);
            System.out.println("DEBUG: Found " + empInv.size() + " inventories for this employee");

            if (empInv.isEmpty()) {
                System.out.println("⚠️ WARNING: Employee has NO store assignments!");
            }
            return empInv;
        }
        else {
            System.out.println("DEBUG: USER (" + role + ") - NO ACCESS to stock management");
            return new java.util.ArrayList<>();
        }
    }

    private void loadItems() {
        tableModel.setRowCount(0);
        Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();
        if (selectedInventory == null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ No inventory selected!");
            return;
        }

        System.out.println("DEBUG: Loading items for Inventory ID: " + selectedInventory.getId());

        List<Item> items = ItemRepository.readItems();
        System.out.println("DEBUG: Total items in DB: " + items.size());

        int count = 0;
        for (Item item : items) {
            if (item.getInventoryId() == selectedInventory.getId()) {
                System.out.println("DEBUG: Found item - " + item.getName() + " for inventory " + selectedInventory.getId());
                tableModel.addRow(new Object[]{
                        item.getId(),
                        item.getName(),
                        String.format("%.2f %s", item.getPrice(), CURRENCY),
                        item.getStock()
                });
                count++;
            }
        }

        if (count == 0) {
            messageLabel.setForeground(Color.ORANGE);
            messageLabel.setText("⚠️ No items in this inventory. Add one!");
        } else {
            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ " + count + " item(s) loaded!");
        }
    }

    private void addItem() {
        Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();
        if (selectedInventory == null) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an inventory first!");
            return;
        }

        JPanel inputPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JTextField nameField = new JTextField();
        JTextField priceField = new JTextField();
        JTextField stockField = new JTextField();

        inputPanel.add(new JLabel("Item Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Price (" + CURRENCY + "):"));
        inputPanel.add(priceField);
        inputPanel.add(new JLabel("Stock Quantity:"));
        inputPanel.add(stockField);

        int result = JOptionPane.showConfirmDialog(this, inputPanel, "Add New Item", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            try {
                String name = nameField.getText().trim();
                double price = Double.parseDouble(priceField.getText().trim());
                int stock = Integer.parseInt(stockField.getText().trim());

                if (name.isEmpty()) {
                    messageLabel.setForeground(Color.RED);
                    messageLabel.setText("❌ Item name cannot be empty!");
                    return;
                }

                if (price < 0 || stock < 0) {
                    messageLabel.setForeground(Color.RED);
                    messageLabel.setText("❌ Price and stock cannot be negative!");
                    return;
                }

                System.out.println("DEBUG: Adding item - Name: " + name + ", Price: " + price +
                        ", Stock: " + stock + ", InventoryID: " + selectedInventory.getId());

                Item item = new Item(0, name, price, stock, selectedInventory.getId());
                ItemRepository.createItem(item);

                System.out.println("DEBUG: Item creation query executed. Waiting for DB...");

                // Recharger après 1000ms pour laisser le temps à la BD
                Timer timer = new Timer(1000, e -> {
                    System.out.println("DEBUG: Timer fired - Reloading items...");
                    loadItems();
                });
                timer.setRepeats(false);
                timer.start();

            } catch (NumberFormatException ex) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Invalid input!");
                System.out.println("DEBUG: NumberFormatException - " + ex.getMessage());
            }
        }
    }

    private void increaseStock() {
        int row = itemTable.getSelectedRow();
        if (row >= 0) {
            String quantityStr = JOptionPane.showInputDialog("Enter quantity to add:");
            if (quantityStr != null) {
                quantityStr = quantityStr.trim();
                if (!quantityStr.isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(quantityStr);
                        if (quantity <= 0) {
                            messageLabel.setForeground(Color.RED);
                            messageLabel.setText("❌ Quantity must be positive!");
                            return;
                        }

                        int itemId = ((Number) tableModel.getValueAt(row, 0)).intValue();
                        String name = (String) tableModel.getValueAt(row, 1);
                        String priceStr = (String) tableModel.getValueAt(row, 2);
                        int currentStock = ((Number) tableModel.getValueAt(row, 3)).intValue();

                        String cleaned = priceStr.replaceAll("[^0-9,\\.\\-]", "").replace(',', '.').trim();
                        double price = Double.parseDouble(cleaned);

                        Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();

                        int newStock = currentStock + quantity;
                        Item item = new Item(itemId, name, price, newStock, selectedInventory.getId());
                        ItemRepository.updateItem(item);

                        messageLabel.setForeground(Color.GREEN);
                        messageLabel.setText("✅ Stock increased by " + quantity + "!");
                        loadItems();
                    } catch (NumberFormatException ex) {
                        messageLabel.setForeground(Color.RED);
                        messageLabel.setText("❌ Please enter a valid number!");
                    } catch (ClassCastException ex) {
                        messageLabel.setForeground(Color.RED);
                        messageLabel.setText("❌ Table data type error.");
                    }
                    return;
                }
            }
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please enter a valid number!");
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an item!");
        }
    }

    private void decreaseStock() {
        int row = itemTable.getSelectedRow();
        if (row >= 0) {
            String quantityStr = JOptionPane.showInputDialog("Enter quantity to remove:");
            if (quantityStr != null) {
                quantityStr = quantityStr.trim();
                if (!quantityStr.isEmpty()) {
                    try {
                        int quantity = Integer.parseInt(quantityStr);
                        if (quantity <= 0) {
                            messageLabel.setForeground(Color.RED);
                            messageLabel.setText("❌ Quantity must be positive!");
                            return;
                        }

                        int itemId = ((Number) tableModel.getValueAt(row, 0)).intValue();
                        String name = (String) tableModel.getValueAt(row, 1);
                        String priceStr = (String) tableModel.getValueAt(row, 2);
                        int currentStock = ((Number) tableModel.getValueAt(row, 3)).intValue();

                        String cleaned = priceStr.replaceAll("[^0-9,\\.\\-]", "").replace(',', '.').trim();
                        double price = Double.parseDouble(cleaned);

                        Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();

                        if (currentStock < quantity) {
                            messageLabel.setForeground(Color.RED);
                            messageLabel.setText("❌ Not enough stock! Current: " + currentStock);
                            return;
                        }

                        int newStock = currentStock - quantity;
                        Item item = new Item(itemId, name, price, newStock, selectedInventory.getId());
                        ItemRepository.updateItem(item);

                        messageLabel.setForeground(Color.GREEN);
                        messageLabel.setText("✅ Stock decreased by " + quantity + "!");
                        loadItems();
                    } catch (NumberFormatException ex) {
                        messageLabel.setForeground(Color.RED);
                        messageLabel.setText("❌ Please enter a valid number!");
                    } catch (ClassCastException ex) {
                        messageLabel.setForeground(Color.RED);
                        messageLabel.setText("❌ Table data type error.");
                    }
                    return;
                }
            }
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please enter a valid number!");
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an item!");
        }
    }

    private void editItem() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an item to edit.");
            return;
        }

        try {
            int itemId = ((Number) tableModel.getValueAt(row, 0)).intValue();
            String name = (String) tableModel.getValueAt(row, 1);
            String priceStr = (String) tableModel.getValueAt(row, 2);
            int stock = ((Number) tableModel.getValueAt(row, 3)).intValue();

            String cleanedPrice = priceStr.replaceAll("[^0-9,\\.\\-]", "").replace(',', '.').trim();
            double price = Double.parseDouble(cleanedPrice);

            JPanel inputPanel = new JPanel(new GridLayout(3, 2, 10, 10));
            inputPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

            JTextField nameField = new JTextField(name);
            JTextField priceField = new JTextField(String.valueOf(price));
            JTextField stockField = new JTextField(String.valueOf(stock));

            inputPanel.add(new JLabel("Item Name:"));
            inputPanel.add(nameField);
            inputPanel.add(new JLabel("Price (" + CURRENCY + "):"));
            inputPanel.add(priceField);
            inputPanel.add(new JLabel("Stock Quantity:"));
            inputPanel.add(stockField);

            int result = JOptionPane.showConfirmDialog(this, inputPanel, "Edit Item", JOptionPane.OK_CANCEL_OPTION);
            if (result != JOptionPane.OK_OPTION) return;

            String newName = nameField.getText().trim();
            String newPriceStr = priceField.getText().trim();
            String newStockStr = stockField.getText().trim();

            if (newName.isEmpty()) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Item name cannot be empty!");
                return;
            }

            double newPrice = Double.parseDouble(newPriceStr.replaceAll("[^0-9,\\.\\-]", "").replace(',', '.').trim());
            int newStock = Integer.parseInt(newStockStr);

            if (newPrice < 0 || newStock < 0) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Price and stock cannot be negative!");
                return;
            }

            Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();
            Item item = new Item(itemId, newName, newPrice, newStock, selectedInventory.getId());
            ItemRepository.updateItem(item);

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ Item updated successfully!");
            loadItems();
        } catch (NumberFormatException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Invalid number format!");
        } catch (ClassCastException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Table data type error.");
        } catch (IllegalArgumentException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ " + ex.getMessage());
        }
    }

    private void deleteItem() {
        int row = itemTable.getSelectedRow();
        if (row < 0) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an item to delete.");
            return;
        }

        try {
            int itemId = ((Number) tableModel.getValueAt(row, 0)).intValue();
            String name = (String) tableModel.getValueAt(row, 1);
            String priceStr = (String) tableModel.getValueAt(row, 2);
            int stock = ((Number) tableModel.getValueAt(row, 3)).intValue();

            String cleanedPrice = priceStr.replaceAll("[^0-9,\\.\\-]", "").replace(',', '.').trim();
            double price = Double.parseDouble(cleanedPrice);

            int confirm = JOptionPane.showConfirmDialog(this, "Delete item: " + name + " ?");
            if (confirm != JOptionPane.YES_OPTION) return;

            Inventory selectedInventory = (Inventory) inventoryComboBox.getSelectedItem();
            Item item = new Item(itemId, name, price, stock, selectedInventory.getId());
            ItemRepository.deleteItem(item);

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ Item deleted successfully!");
            loadItems();
        } catch (NumberFormatException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Invalid number format!");
        } catch (ClassCastException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Table data type error.");
        } catch (IllegalArgumentException ex) {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ " + ex.getMessage());
        }
    }
}