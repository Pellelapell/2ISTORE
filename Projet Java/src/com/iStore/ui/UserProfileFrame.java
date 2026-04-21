package com.iStore.ui;

import com.iStore.models.User;
import com.iStore.repositories.UserRepository;

import javax.swing.*;
import java.awt.*;

public class UserProfileFrame extends JFrame {
    private JLabel emailLabel;
    private JLabel usernameLabel;
    private JLabel roleLabel;
    private JButton backBtn;

    public UserProfileFrame(User user) {
        setTitle("iStore - User Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(15, 15, 15, 15);

        // Title
        JLabel titleLabel = new JLabel("User Profile");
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

        emailLabel = new JLabel(user.getEmail());
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(emailLabel, gbc);

        // Username
        JLabel usernameTitleLabel = new JLabel("Username:");
        usernameTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(usernameTitleLabel, gbc);

        usernameLabel = new JLabel(user.getPseudo());
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(usernameLabel, gbc);

        // Role
        JLabel roleTitleLabel = new JLabel("Role:");
        roleTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(roleTitleLabel, gbc);

        roleLabel = new JLabel(user.getRole());
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(roleLabel, gbc);

        // Back Button
        backBtn = new JButton("Back");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        panel.add(backBtn, gbc);

        add(panel);
        setVisible(true);
    }
}
