package com.iStore.models;

public class Item {
    private int id;
    private String name;
    private double price;
    private int stock;
    private int inventoryId;

    public Item(int id, String name, double price, int stock, int inventoryId) {
        if (id < 0 || name == null || name.trim().isEmpty() || price < 0 || stock < 0) {
            throw new IllegalArgumentException("Invalid arguments for Item creation.");
        }
        this.id = id;
        this.name = name;
        this.price = price;
        this.stock = stock;
        this.inventoryId = inventoryId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id < 0) {
            throw new IllegalArgumentException("Id cannot be negative.");
        }
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Name cannot be null or empty.");
        }
        this.name = name;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        if (price < 0) {
            throw new IllegalArgumentException("Price cannot be negative.");
        }
        this.price = price;
    }

    public int getStock() {
        return stock;
    }

    public void setStock(int stock) {
        if (stock < 0) {
            throw new IllegalArgumentException("Stock cannot be negative.");
        }
        this.stock = stock;
    }

    public int getInventoryId() {
        return inventoryId;
    }

    public void setInventoryId(int inventoryId) {
        this.inventoryId = inventoryId;
    }

    public void increaseStock(int quantity) {
        if (quantity < 0) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.stock += quantity;
    }

    public void decreaseStock(int quantity) {
        if (quantity < 0 || quantity > this.stock) {
            throw new IllegalArgumentException("Quantity cannot be negative.");
        }
        this.stock -= quantity;
    }

    public double getTotalValue() {
        return this.stock * this.price;
    }

    @Override
    public String toString() {
        return "Item{" +
                "id=" + id +
                ", name='" + name + '\'' +
                ", price=" + price +
                ", stock=" + stock +
                ", inventoryId=" + inventoryId +
                '}';
    }
}
