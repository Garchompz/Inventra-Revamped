package com.example.inventra;

import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;

public class DummyData {

    public static void insertInventory() {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        addItem(db,
                "item_001",
                "Laptop Lenovo ThinkPad",
                "Laptop",
                "https://images.unsplash.com/photo-1517336714731-489689fd1ca8",
                "Laptop bisnis yang tangguh dan andal untuk keperluan pemrograman dan pekerjaan laboratorium."
        );

        addItem(db,
                "item_002",
                "Laptop ASUS VivoBook",
                "Laptop",
                "https://images.unsplash.com/photo-1525547719571-a2d4ac8945e2",
                "Laptop ringan dan portabel yang cocok untuk mahasiswa."
        );

        addItem(db,
                "item_003",
                "Mouse Logitech M185",
                "Peripheral",
                "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04",
                "Mouse nirkabel ergonomis dengan respons cepat."
        );

        addItem(db,
                "item_004",
                "Keyboard Mechanical RGB",
                "Peripheral",
                "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04",
                "Keyboard mekanikal dengan lampu RGB."
        );

        addItem(db,
                "item_005",
                "Monitor LG 24 Inch",
                "Monitor",
                "https://images.unsplash.com/photo-1587825140708-dfaf72ae4b04",
                "Monitor layar lebar 24 inci untuk multitasking."
        );
    }

    private static void addItem(
            FirebaseFirestore db,
            String documentId,
            String name,
            String category,
            String imageUrl,
            String description
    ) {

        Map<String, Object> item = new HashMap<>();
        item.put("name", name);
        item.put("category", category);
        item.put("imageUrl", imageUrl);
        item.put("description", description);

        item.put("status", "available"); // available | borrowed | unavailable
        item.put("borrowedBy", null);
        item.put("borrowDate", null);
        item.put("returnDate", null);
        item.put("damageReason", "");

        // 🔑 SET DOCUMENT ID MANUAL
        db.collection("items")
                .document(documentId)
                .set(item);
    }
}
