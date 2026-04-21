package com.iStore.models;

public class User {
    private int id;
    private String email;
    private String pseudo;
    private String passwordHash;
    private String role;

    // Constantes pour les rôles
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_EMPLOYEE = "EMPLOYEE";

    public User(int id, String email, String pseudo, String passwordHash, String role) {
        validate(email != null && email.contains("@"), "Invalid email format.");
        validate(pseudo != null && !pseudo.trim().isEmpty(), "Pseudo cannot be empty.");
        validate(passwordHash != null && !passwordHash.trim().isEmpty(), "Password hash cannot be empty.");
        validate(isValidRole(role), "Invalid role.");

        this.id = id;
        this.email = email;
        this.pseudo = pseudo;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    // constructeur sans ID (utile pour créer de nouveaux utilisateurs???)
    public User(String email, String pseudo, String passwordHash, String role) {
        this.email = email;
        this.pseudo = pseudo;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    //constructeur pour l'authentification
    public User(String email, String passwordHash) {
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        validate(id >= 0, "Id cannot be negative.");
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        validate(email != null && email.contains("@"), "Invalid email format.");
        this.email = email;
    }

    public String getPseudo() {
        return pseudo;
    }

    public void setPseudo(String pseudo) {
        validate(pseudo != null && !pseudo.trim().isEmpty(), "Pseudo cannot be empty.");
        this.pseudo = pseudo;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        validate(passwordHash != null && !passwordHash.trim().isEmpty(), "Password hash cannot be empty.");
        this.passwordHash = passwordHash;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        validate(isValidRole(role), "Invalid role.");
        this.role = role;
    }

    // Vérifie si le rôle est valide
    private boolean isValidRole(String role) {
        return ROLE_ADMIN.equals(role) || ROLE_EMPLOYEE.equals(role);
    }

    private void validate(boolean condition, String message) {
        if (!condition) {
            throw new IllegalArgumentException(message);
        }
    }

    @Override
    public String toString() {
        return "User{id=" + id +
                ", email='" + email + '\'' +
                ", pseudo='" + pseudo + '\'' +
                ", role='" + role + '\'' +
                '}';
    }
}
