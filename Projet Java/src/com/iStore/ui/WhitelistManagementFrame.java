package com.iStore.ui;

import com.iStore.models.SessionManager;
import com.iStore.models.Whitelist;
import com.iStore.models.User;
import com.iStore.repositories.WhitelistRepository;
import com.iStore.repositories.UserRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class WhitelistManagementFrame extends JFrame {
    private JTable whitelistTable;
    private DefaultTableModel tableModel;
    private JButton addEmailBtn;
    private JButton removeEmailBtn;
    private JButton backBtn;
    private JLabel messageLabel;

    public WhitelistManagementFrame() {
        if (!SessionManager.getCurrentUserRole().equals("ADMIN")) {
            JOptionPane.showMessageDialog(null, "❌ Only admins can manage whitelist!");
            return;
        }

        setTitle("iStore - Whitelist Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title
        JLabel titleLabel = new JLabel("Email Whitelist Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        panel.add(titleLabel, BorderLayout.NORTH);

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Email"}, 0);
        whitelistTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(whitelistTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Message Label
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.GREEN);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addEmailBtn = new JButton("Add Email");
        addEmailBtn.addActionListener(e -> addEmail());
        buttonPanel.add(addEmailBtn);

        removeEmailBtn = new JButton("Remove Email");
        removeEmailBtn.setBackground(new Color(204, 0, 0));
        removeEmailBtn.setForeground(Color.WHITE);
        removeEmailBtn.addActionListener(e -> removeEmail());
        buttonPanel.add(removeEmailBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(messageLabel, BorderLayout.NORTH);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        panel.add(southPanel, BorderLayout.SOUTH);

        add(panel);
        loadWhitelist();
        setVisible(true);
    }

    private void loadWhitelist() {
        tableModel.setRowCount(0);
        List<Whitelist> whitelist = WhitelistRepository.readWhitelist();
        for (Whitelist w : whitelist) {
            tableModel.addRow(new Object[]{w.getId(), w.getEmail()});
        }
    }

    private void addEmail() {
        String email = JOptionPane.showInputDialog("Enter email to whitelist:");
        if (email != null && !email.isEmpty()) {
            if (!email.contains("@")) {
                messageLabel.setForeground(Color.RED);
                messageLabel.setText("❌ Invalid email format!");
                return;
            }

            // Créer un User temporaire pour passer à addWhitelist
            User tempUser = new User(email, "temp", "temp", "USER");
            WhitelistRepository.addWhitelist(tempUser);

            messageLabel.setForeground(Color.GREEN);
            messageLabel.setText("✅ Email whitelisted successfully!");
            loadWhitelist();
        }
    }

    private void removeEmail() {
        int row = whitelistTable.getSelectedRow();
        if (row >= 0) {
            int whitelistId = (int) tableModel.getValueAt(row, 0);
            String email = (String) tableModel.getValueAt(row, 1);

            int confirm = JOptionPane.showConfirmDialog(this, "Remove " + email + " from whitelist?");
            if (confirm == JOptionPane.YES_OPTION) {
                Whitelist whitelist = new Whitelist(email, whitelistId);
                WhitelistRepository.deleteWhitelist(whitelist);
                messageLabel.setForeground(Color.GREEN);
                messageLabel.setText("✅ Email removed from whitelist!");
                loadWhitelist();
            }
        } else {
            messageLabel.setForeground(Color.RED);
            messageLabel.setText("❌ Please select an email to remove.");
        }
    }
}