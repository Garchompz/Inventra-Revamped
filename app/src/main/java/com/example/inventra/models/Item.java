package com.example.inventra.models;

import com.google.firebase.Timestamp;

public class Item {

    public String id;
    public String name;
    public String category;
    public String imageUrl;

    // available | borrowed | unavailable
    public String status;

    public String borrowedBy;
    public Timestamp borrowDate;
    public Timestamp returnDate;

    // deskripsi asli item
    public String description;

    // alasan rusak (admin)
    public String damageReason;

    public Item() {}
}
