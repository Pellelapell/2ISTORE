package com.iStore.models;

public class Employee {

    private int id;
    private String Username;
    private int UserId;
    private int StoreId;



    public Employee(int id, String Username, int UserId, int StoreId) {
        this.id = id;
        this.Username = Username;
        this.UserId = UserId;
        this.StoreId = StoreId;
    }

    public Employee() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return Username;
    }

    public void setUsername(String username) {
        Username = username;
    }

    public int getUserId() {
        return UserId;
    }

    public void setUserId(int userId) {
        UserId = userId;
    }

    public int getStoreId() {
        return StoreId;
    }

    public void setStoreId(int storeId) {
        StoreId = storeId;
    }

    @Override
    public String toString() {
        return "Employee{" +
                "id=" + id +
                ", Username='" + Username + '\'' +
                ", UserId=" + UserId +
                ", StoreId=" + StoreId +
                '}';
    }
}
