package com.example.inventra.models;

public class InventoryItem {

    public String id, name, category, status;

    public InventoryItem() {}

    public InventoryItem(String id, String name, String category, String status) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.status = status;
    }
}
