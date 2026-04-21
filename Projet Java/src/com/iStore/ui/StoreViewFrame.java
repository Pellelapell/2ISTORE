package com.iStore.ui;

import com.iStore.models.SessionManager;
import com.iStore.repositories.ItemRepository;
import com.iStore.models.Item;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class StoreViewFrame extends JFrame {
    private JTable itemTable;
    private DefaultTableModel tableModel;
    private JButton backBtn;

    public StoreViewFrame() {
        setTitle("iStore - Store");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Price", "Stock"}, 0);
        itemTable = new JTable(tableModel);
        itemTable.setEnabled(false);
        JScrollPane scrollPane = new JScrollPane(itemTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Back Button
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
        loadItems();
        setVisible(true);
    }

    private void loadItems() {
        tableModel.setRowCount(0);
        List<Item> items = ItemRepository.readItems();
        for (Item item : items) {
            if (item.getStock() > 0) {
                tableModel.addRow(new Object[]{item.getId(), item.getName(), item.getPrice(), item.getStock()});
            }
        }
    }
}