package com.iStore.ui;

import com.iStore.models.User;
import com.iStore.repositories.UserRepository;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Frame pour consulter le profil d'un autre utilisateur
 */
public class UserSearchFrame extends JFrame {
    private JLabel emailLabel;
    private JLabel usernameLabel;
    private JLabel roleLabel;
    private JLabel resultLabel;
    private JButton backBtn;

    public UserSearchFrame(String searchEmail) {
        setTitle("iStore - User Profile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(500, 350);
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

        // Result Label
        resultLabel = new JLabel("");
        resultLabel.setForeground(Color.RED);
        resultLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        panel.add(resultLabel, gbc);

        // Email
        JLabel emailTitleLabel = new JLabel("Email:");
        emailTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 1;
        panel.add(emailTitleLabel, gbc);

        emailLabel = new JLabel("");
        emailLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(emailLabel, gbc);

        // Username
        JLabel usernameTitleLabel = new JLabel("Username:");
        usernameTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(usernameTitleLabel, gbc);

        usernameLabel = new JLabel("");
        usernameLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(usernameLabel, gbc);

        // Role
        JLabel roleTitleLabel = new JLabel("Role:");
        roleTitleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(roleTitleLabel, gbc);

        roleLabel = new JLabel("");
        roleLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        panel.add(roleLabel, gbc);

        // Back Button
        backBtn = new JButton("Back");
        backBtn.setFont(new Font("Arial", Font.PLAIN, 12));
        backBtn.addActionListener(e -> dispose());
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.gridwidth = 2;
        panel.add(backBtn, gbc);

        add(panel);
        loadUser(searchEmail);
        setVisible(true);
    }

    private void loadUser(String email) {
        List<User> users = UserRepository.readUsers();
        boolean found = false;

        for (User user : users) {
            if (user.getEmail().equals(email)) {
                emailLabel.setText(user.getEmail());
                usernameLabel.setText(user.getPseudo());
                roleLabel.setText(user.getRole());
                found = true;
                break;
            }
        }

        if (!found) {
            resultLabel.setText("❌ User not found!");
            emailLabel.setText("N/A");
            usernameLabel.setText("N/A");
            roleLabel.setText("N/A");
        }
    }
}