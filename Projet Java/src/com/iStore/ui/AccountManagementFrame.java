package com.iStore.ui;

import com.iStore.models.SessionManager;
import com.iStore.repositories.UserRepository;

import javax.swing.*;
import java.awt.*;

public class AccountManagementFrame extends JFrame {
    private JLabel emailLabel;
    private JLabel usernameLabel;
    private JButton changePasswordBtn;
    private JButton backBtn;

    public AccountManagementFrame() {
        setTitle("iStore - My Account");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        // Title
        JLabel titleLabel = new JLabel("My Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Email
        JLabel emailTitleLabel = new JLabel("Email:");
        emailTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(emailTitleLabel, gbc);

        emailLabel = new JLabel(SessionManager.getCurrentUserEmail());
        gbc.gridx = 1;
        panel.add(emailLabel, gbc);

        // Username
        JLabel usernameTitleLabel = new JLabel("User ID:");
        usernameTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(usernameTitleLabel, gbc);

        usernameLabel = new JLabel(String.valueOf(SessionManager.getCurrentUserId()));
        gbc.gridx = 1;
        panel.add(usernameLabel, gbc);

        // Change Password Button
        changePasswordBtn = new JButton("Change Password");
        changePasswordBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        changePasswordBtn.addActionListener(e -> changePassword());
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 1;
        panel.add(changePasswordBtn, gbc);

        // Back Button
        backBtn = new JButton("Back");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());
        gbc.gridx = 1;
        panel.add(backBtn, gbc);

        add(panel);
        setVisible(true);
    }

    private void changePassword() {
        JPasswordField oldPasswordField = new JPasswordField();
        JPasswordField newPasswordField = new JPasswordField();
        JPasswordField confirmPasswordField = new JPasswordField();

        JPanel inputPanel = new JPanel(new GridLayout(3, 2));
        inputPanel.add(new JLabel("Current Password:"));
        inputPanel.add(oldPasswordField);
        inputPanel.add(new JLabel("New Password:"));
        inputPanel.add(newPasswordField);
        inputPanel.add(new JLabel("Confirm Password:"));
        inputPanel.add(confirmPasswordField);

        int result = JOptionPane.showConfirmDialog(this, inputPanel, "Change Password", JOptionPane.OK_CANCEL_OPTION);

        if (result == JOptionPane.OK_OPTION) {
            String oldPassword = new String(oldPasswordField.getPassword());
            String newPassword = new String(newPasswordField.getPassword());
            String confirmPassword = new String(confirmPasswordField.getPassword());

            if (!newPassword.equals(confirmPassword)) {
                JOptionPane.showMessageDialog(this, "Passwords do not match!");
                return;
            }

            JOptionPane.showMessageDialog(this, "Password change functionality being implemented...");
        }
    }
}
