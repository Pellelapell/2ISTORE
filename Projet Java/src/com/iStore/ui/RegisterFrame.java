package com.iStore.ui;

import com.iStore.models.User;
import com.iStore.repositories.UserRepository;
import com.iStore.repositories.WhitelistRepository;
import com.iStore.utils.EmailValidator;

import javax.swing.*;
import java.awt.*;

public class RegisterFrame extends JFrame {
    private JTextField emailField;
    private JTextField pseudoField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JComboBox<String> roleComboBox;
    private JButton registerButton;
    private JButton backButton;
    private JLabel messageLabel;

    public RegisterFrame() {
        setTitle("iStore - Register");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel panel = new JPanel();
        panel.setLayout(new GridBagLayout());
        panel.setBackground(new Color(240, 240, 240));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Register New Account");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        panel.add(titleLabel, gbc);

        // Email
        JLabel emailLabel = new JLabel("Email:");
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 1;
        panel.add(emailLabel, gbc);

        emailField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(emailField, gbc);

        // Pseudo
        JLabel pseudoLabel = new JLabel("Username:");
        gbc.gridx = 0;
        gbc.gridy = 2;
        panel.add(pseudoLabel, gbc);

        pseudoField = new JTextField(20);
        gbc.gridx = 1;
        panel.add(pseudoField, gbc);

        // Password
        JLabel passwordLabel = new JLabel("Password:");
        gbc.gridx = 0;
        gbc.gridy = 3;
        panel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(passwordField, gbc);

        // Confirm Password
        JLabel confirmLabel = new JLabel("Confirm Password:");
        gbc.gridx = 0;
        gbc.gridy = 4;
        panel.add(confirmLabel, gbc);

        confirmPasswordField = new JPasswordField(20);
        gbc.gridx = 1;
        panel.add(confirmPasswordField, gbc);

        // Role
        JLabel roleLabel = new JLabel("Role:");
        gbc.gridx = 0;
        gbc.gridy = 5;
        panel.add(roleLabel, gbc);

        roleComboBox = new JComboBox<>(new String[]{"USER", "EMPLOYEE"});
        gbc.gridx = 1;
        panel.add(roleComboBox, gbc);

        // Message
        messageLabel = new JLabel("");
        messageLabel.setForeground(Color.RED);
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.gridwidth = 2;
        panel.add(messageLabel, gbc);

        // Register Button
        registerButton = new JButton("Register");
        registerButton.setBackground(new Color(0, 153, 0));
        registerButton.setForeground(Color.WHITE);
        registerButton.setFont(new Font("Arial", Font.BOLD, 12));
        registerButton.addActionListener(e -> handleRegister());
        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.gridwidth = 1;
        panel.add(registerButton, gbc);

        // Back Button
        backButton = new JButton("Back to Login");
        backButton.setBackground(new Color(0, 102, 204));
        backButton.setForeground(Color.WHITE);
        backButton.setFont(new Font("Arial", Font.BOLD, 12));
        backButton.addActionListener(e -> backToLogin());
        gbc.gridx = 1;
        panel.add(backButton, gbc);

        add(panel);
        setVisible(true);
    }

    private void handleRegister() {
        String email = emailField.getText().trim();
        String pseudo = pseudoField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String role = (String) roleComboBox.getSelectedItem();

        boolean isFirstUser = UserRepository.readUsers().isEmpty();
        if (isFirstUser) {
            role = "ADMIN";
        }

        if (email.isEmpty() || pseudo.isEmpty() || password.isEmpty()) {
            messageLabel.setText("All fields are required!");
            return;
        }

        if (!EmailValidator.isValidEmail(email)) {
            messageLabel.setText("Invalid email format!");
            return;
        }

        if (!WhitelistRepository.isEmailWhitelisted(email)) {
            messageLabel.setText("Email n'est pas encore whitelisted ! Contactez l'admin pour l'ajouter.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            messageLabel.setText("Passwords do not match!");
            return;
        }

        if (UserRepository.isEmailTaken(email)) {
            messageLabel.setText("Email already registered!");
            return;
        }

        User user = new User(email, pseudo, password, role);
        UserRepository.createUser(user);

        messageLabel.setForeground(Color.GREEN);
        messageLabel.setText("Registration successful! Redirecting to login...");

        Timer timer = new Timer(2000, e -> backToLogin());
        timer.setRepeats(false);
        timer.start();
    }

    private void backToLogin() {
        dispose();
        new LoginFrame();
    }
}