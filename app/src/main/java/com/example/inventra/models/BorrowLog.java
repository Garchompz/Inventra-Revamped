package com.example.inventra.models;

import com.google.firebase.Timestamp;

public class BorrowLog {

    public String itemId;
    public String itemName;
    public String itemImage;
    public String category;

    public String userId;
    public String username;

    public String status;
    public Timestamp borrowDate;
    public Timestamp returnDate;

    public BorrowLog() {}
}
