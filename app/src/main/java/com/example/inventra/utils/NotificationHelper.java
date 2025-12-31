package com.example.inventra.utils;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Build;

import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.example.inventra.R;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;

public class NotificationHelper {

    public static void checkReturnReminder(
            Context context,
            FirebaseFirestore db,
            String userId
    ) {

        if (userId == null) return;

        db.collection("items")
                .whereEqualTo("borrowedBy", userId)
                .whereEqualTo("status", "borrowed")
                .get()
                .addOnSuccessListener(snap -> {

                    long now = System.currentTimeMillis();

                    for (DocumentSnapshot d : snap) {

                        if (d.getTimestamp("returnDate") == null) continue;

                        long returnTime =
                                d.getTimestamp("returnDate").toDate().getTime();

                        long diff = returnTime - now;

                        // ===== H-1 DAY =====
                        if (diff <= 24 * 60 * 60 * 1000L &&
                                diff > 23 * 60 * 60 * 1000L) {

                            sendOnce(context, db, userId, d,
                                    "reminder_day",
                                    "Return Reminder",
                                    d.getString("name")
                                            + " must be returned tomorrow");
                        }

                        // ===== H-3 HOURS =====
                        if (diff <= 3 * 60 * 60 * 1000L &&
                                diff > 2 * 60 * 60 * 1000L) {

                            sendOnce(context, db, userId, d,
                                    "reminder_hour",
                                    "Urgent Return Reminder",
                                    d.getString("name")
                                            + " must be returned within 3 hours");
                        }
                    }
                });
    }

    public static void deleteNotifications(FirebaseFirestore db, String userId, String itemId) { // delete notif after return
        db.collection("notifications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("itemId", itemId)
                .get()
                .addOnSuccessListener(snap -> {
                    for (DocumentSnapshot doc : snap) {
                        // for each notification found for this item
                        db.collection("notifications").document(doc.getId()).delete();
                    }
                });
    }

    private static void sendOnce(
            Context context,
            FirebaseFirestore db,
            String userId,
            DocumentSnapshot item,
            String type,
            String title,
            String message
    ) {

        db.collection("notifications")
                .whereEqualTo("userId", userId)
                .whereEqualTo("itemId", item.getId())
                .whereEqualTo("type", type)
                .limit(1)
                .get()
                .addOnSuccessListener(snap -> {

                    if (!snap.isEmpty()) return;

                    Map<String, Object> n = new HashMap<>();
                    n.put("userId", userId);
                    n.put("itemId", item.getId());
                    n.put("itemName", item.getString("name"));
                    n.put("title", title);
                    n.put("message", message);
                    n.put("type", type);
                    n.put("createdAt", Timestamp.now());
                    n.put("read", false);

                    db.collection("notifications").add(n)
                            .addOnSuccessListener(documentReference -> {
                                showSystemNotification(context, title, message);
                            });
                });
    }

    private static void showSystemNotification(Context context, String title, String message) {
        String CHANNEL_ID = "inventra_reminders";

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Inventory Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.inventra)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        // tirmisu -> 13+, requires permission
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {
                // If permission not granted -> return
                return;
            }
        }

        // show notif using current time as unique ID
        NotificationManagerCompat.from(context).notify((int) System.currentTimeMillis(), builder.build());
    }
}
