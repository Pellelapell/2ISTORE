package com.iStore.models;

public class Whitelist {
    private int id;
    private String email;

    public Whitelist(String email, int id) {
        this.email = email;
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    @Override
    public String toString() {
        return "Whitelist{" +
                "id=" + id +
                ", email='" + email + '\'' +
                '}';
    }
}
