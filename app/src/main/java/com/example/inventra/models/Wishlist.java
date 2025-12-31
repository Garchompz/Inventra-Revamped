package com.example.inventra.models;

import com.google.firebase.Timestamp;

public class Wishlist {

    public String id;
    public String userId;
    public String itemId;
    public Timestamp createdAt;

    public Wishlist() {}

    public Wishlist(String id, String userId, String itemId, Timestamp createdAt) {
        this.id = id;
        this.userId = userId;
        this.itemId = itemId;
        this.createdAt = createdAt;
    }
}
