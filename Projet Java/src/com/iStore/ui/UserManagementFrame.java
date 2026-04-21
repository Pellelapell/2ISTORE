package com.iStore.ui;

import com.iStore.models.User;
import com.iStore.repositories.UserRepository;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserManagementFrame extends JFrame {
    private JTable userTable;
    private DefaultTableModel tableModel;
    private JButton addUserBtn;
    private JButton editUserBtn;
    private JButton deleteUserBtn;
    private JButton backBtn;

    public UserManagementFrame() {
        setTitle("iStore - User Management");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(800, 500);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Table
        tableModel = new DefaultTableModel(new String[]{"ID", "Email", "Username", "Role"}, 0);
        userTable = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(userTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        addUserBtn = new JButton("Add User");
        addUserBtn.addActionListener(e -> addUser());
        buttonPanel.add(addUserBtn);

        editUserBtn = new JButton("Edit User");
        editUserBtn.addActionListener(e -> editUser());
        buttonPanel.add(editUserBtn);

        deleteUserBtn = new JButton("Delete User");
        deleteUserBtn.setBackground(new Color(204, 0, 0));
        deleteUserBtn.setForeground(Color.WHITE);
        deleteUserBtn.addActionListener(e -> deleteUser());
        buttonPanel.add(deleteUserBtn);

        backBtn = new JButton("Back");
        backBtn.addActionListener(e -> dispose());
        buttonPanel.add(backBtn);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        add(panel);
        loadUsers();
        setVisible(true);
    }

    private void loadUsers() {
        tableModel.setRowCount(0);
        List<User> users = UserRepository.readUsers();
        for (User user : users) {
            tableModel.addRow(new Object[]{user.getId(), user.getEmail(), user.getPseudo(), user.getRole()});
        }
    }

    private void addUser() {
        String email = JOptionPane.showInputDialog("Enter email:");
        if (email != null && !email.isEmpty()) {
            String pseudo = JOptionPane.showInputDialog("Enter username:");
            if (pseudo != null && !pseudo.isEmpty()) {
                String password = JOptionPane.showInputDialog("Enter password:");
                if (password != null && !password.isEmpty()) {
                    String[] roles = {"ADMIN", "EMPLOYEE"};
                    int roleIndex = JOptionPane.showOptionDialog(this, "Select role:", "Role",
                            JOptionPane.DEFAULT_OPTION, JOptionPane.INFORMATION_MESSAGE, null, roles, roles[0]);

                    if (roleIndex >= 0) {
                        User user = new User(email, pseudo, password, roles[roleIndex]);
                        UserRepository.createUser(user);
                        JOptionPane.showMessageDialog(this, "User added successfully!");
                        loadUsers();
                    }
                }
            }
        }
    }

    private void editUser() {
        int row = userTable.getSelectedRow();
        if (row >= 0) {
            JOptionPane.showMessageDialog(this, "Edit functionality coming soon!");
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to edit.");
        }
    }

    private void deleteUser() {
        int row = userTable.getSelectedRow();
        if (row >= 0) {
            int userId = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this user?");
            if (confirm == JOptionPane.YES_OPTION) {
                UserRepository.deleteUser(userId);
                JOptionPane.showMessageDialog(this, "User deleted successfully!");
                loadUsers();
            }
        } else {
            JOptionPane.showMessageDialog(this, "Please select a user to delete.");
        }
    }
}