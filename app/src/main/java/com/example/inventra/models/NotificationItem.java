package com.example.inventra.models;

import com.google.firebase.Timestamp;

public class NotificationItem {

    public String id;
    public String userId;

    public String title;
    public String message;

    public String itemId;
    public String itemName;

    public String type; // borrow | return | reminder_day | reminder_hour | damage
    public Timestamp createdAt;

    public boolean read;

    public NotificationItem() {}
}
