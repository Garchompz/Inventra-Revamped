package com.example.inventra;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.graphics.PorterDuff;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.inventra.models.Item;
import com.example.inventra.utils.NotificationHelper;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class ItemDetailActivity extends AppCompatActivity {

    ImageView imgItem;
    ImageButton btnBack, btnFavorite;
    TextView txtItemName, txtCategory, txtStatus,
            txtBorrowDate, txtReturnInfo, txtDescription;
    EditText edtReturnDate;
    Button btnBorrow;
    LinearLayout layoutAvailable, layoutNotAvailable;

    FirebaseFirestore db;
    FirebaseUser user;
    Item item;

    Timestamp selectedReturnDate;
    boolean isWishlisted = false;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_item_detail);

        imgItem = findViewById(R.id.imgItem);
        btnBack = findViewById(R.id.btnBack);
        btnFavorite = findViewById(R.id.btnFavorite);

        txtItemName = findViewById(R.id.txtItemName);
        txtCategory = findViewById(R.id.txtCategory);
        txtStatus = findViewById(R.id.txtStatus);
        txtBorrowDate = findViewById(R.id.txtBorrowDate);
        txtReturnInfo = findViewById(R.id.txtReturnInfo);
        txtDescription = findViewById(R.id.txtDescription);

        edtReturnDate = findViewById(R.id.edtReturnDate);
        btnBorrow = findViewById(R.id.btnBorrow);

        layoutAvailable = findViewById(R.id.layoutAvailable);
        layoutNotAvailable = findViewById(R.id.layoutNotAvailable);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        String itemId = getIntent().getStringExtra("ITEM_ID");
        if (itemId != null) itemId = itemId.trim();

        if (itemId == null || itemId.isEmpty() || user == null) {
            Toast.makeText(this, "Item / user tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        btnBack.setOnClickListener(v -> finish());
        edtReturnDate.setOnClickListener(v -> showDateTimePicker());
        btnFavorite.setOnClickListener(v -> toggleWishlist());

        loadItem(itemId);
    }

    private void loadItem(String itemId) {
        db.collection("items")
                .document(itemId)
                .get()
                .addOnSuccessListener(d -> {
                    if (!d.exists()) {
                        toast("Item tidak ditemukan");
                        finish();
                        return;
                    }

                    item = d.toObject(Item.class);
                    if (item == null) {
                        toast("Data item rusak");
                        finish();
                        return;
                    }

                    item.id = d.getId();

                    txtItemName.setText(item.name);
                    txtCategory.setText(item.category);
                    txtDescription.setText(item.description);

                    Glide.with(this)
                            .load(item.imageUrl)
                            .placeholder(R.drawable.ic_item)
                            .into(imgItem);

                    loadWishlistStatus();
                    updateUI();
                })
                .addOnFailureListener(e -> {
                    toast("Gagal memuat item");
                    finish();
                });
    }

    private void updateUI() {

        if ("unavailable".equals(item.status)) {
            txtStatus.setText("Unavailable");
            txtStatus.setTextColor(0xFF9E9E9E);

            imgItem.setColorFilter(0xAA000000, PorterDuff.Mode.DARKEN);
            btnBorrow.setEnabled(false);
            btnBorrow.setText("Unavailable");
            btnBorrow.setAlpha(0.5f);

            layoutAvailable.setVisibility(View.GONE);
            layoutNotAvailable.setVisibility(View.GONE);

            txtReturnInfo.setVisibility(View.VISIBLE);
            txtReturnInfo.setText("Reason: " +
                    (item.damageReason == null || item.damageReason.isEmpty()
                            ? "-" : item.damageReason));
            return;
        }

        imgItem.clearColorFilter();
        btnBorrow.setAlpha(1f);

        if ("available".equals(item.status)) {
            txtStatus.setText("Available");
            txtStatus.setTextColor(0xFF2E7D32);

            layoutAvailable.setVisibility(View.VISIBLE);
            layoutNotAvailable.setVisibility(View.GONE);

            btnBorrow.setEnabled(true);
            btnBorrow.setText("Borrow Item");
            btnBorrow.setOnClickListener(v -> borrowItem());
            return;
        }

        if ("borrowed".equals(item.status)) {
            txtStatus.setText("Borrowed");
            txtStatus.setTextColor(0xFFC62828);

            layoutAvailable.setVisibility(View.GONE);
            layoutNotAvailable.setVisibility(View.VISIBLE);

            txtBorrowDate.setText("Borrowed: " + format(item.borrowDate));
            txtReturnInfo.setText("Return plan: " + format(item.returnDate));

            if (user.getUid().equals(item.borrowedBy)) {
                btnBorrow.setEnabled(true);
                btnBorrow.setText("Return Item");
                btnBorrow.setOnClickListener(v -> returnItem());
            } else {
                btnBorrow.setEnabled(false);
                btnBorrow.setText("Borrowed");
            }
        }
    }

    private void showDateTimePicker() {
        Calendar now = Calendar.getInstance();
        Calendar max = Calendar.getInstance();
        max.add(Calendar.DAY_OF_YEAR, 7);

        DatePickerDialog dp = new DatePickerDialog(
                this,
                (v, y, m, d) -> {
                    Calendar selected = Calendar.getInstance();
                    selected.set(y, m, d);

                    new TimePickerDialog(
                            this,
                            (tv, h, min) -> {
                                selected.set(Calendar.HOUR_OF_DAY, h);
                                selected.set(Calendar.MINUTE, min);

                                if (selected.before(now)) {
                                    toast("Return date must be in the future");
                                    return;
                                }
                                if (selected.after(max)) {
                                    toast("Max return date is 7 days");
                                    return;
                                }

                                selectedReturnDate =
                                        new Timestamp(selected.getTime());
                                edtReturnDate.setText(format(selectedReturnDate));
                            },
                            now.get(Calendar.HOUR_OF_DAY),
                            now.get(Calendar.MINUTE),
                            true
                    ).show();
                },
                now.get(Calendar.YEAR),
                now.get(Calendar.MONTH),
                now.get(Calendar.DAY_OF_MONTH)
        );

        dp.getDatePicker().setMinDate(now.getTimeInMillis());
        dp.getDatePicker().setMaxDate(max.getTimeInMillis());
        dp.show();
    }

    private void borrowItem() {

        if (selectedReturnDate == null) {
            toast("Select return date");
            return;
        }

        Timestamp now = Timestamp.now();

        db.collection("items").document(item.id)
                .update(
                        "status", "borrowed",
                        "borrowedBy", user.getUid(),
                        "borrowDate", now,
                        "returnDate", selectedReturnDate
                );

        Map<String, Object> log = new HashMap<>();
        log.put("itemId", item.id);
        log.put("itemName", item.name);
        log.put("itemImage", item.imageUrl);
        log.put("category", item.category);
        log.put("userId", user.getUid());
        log.put("username", user.getEmail());
        log.put("status", "borrowed");
        log.put("borrowDate", now);
        log.put("returnDate", selectedReturnDate);

        db.collection("borrow_logs").add(log);

        finish();
    }

    private void returnItem() {

        Timestamp now = Timestamp.now();

        db.collection("items").document(item.id)
                .update(
                        "status", "available",
                        "borrowedBy", null,
                        "borrowDate", null,
                        "returnDate", null
                ).addOnSuccessListener(aVoid -> {
                    toast("Succesfully returned " + item.name);

                    NotificationHelper.deleteNotifications(db, user.getUid(), item.id);
                    finish();
                });

        db.collection("borrow_logs")
                .whereEqualTo("itemId", item.id)
                .whereEqualTo("userId", user.getUid())
                .whereEqualTo("status", "borrowed")
                .limit(1)
                .get()
                .addOnSuccessListener(snap -> {
                    if (!snap.isEmpty()) {
                        snap.getDocuments().get(0)
                                .getReference()
                                .update(
                                        "status", "returned",
                                        "returnDate", now
                                );
                    }
                    finish();
                });
    }

    private void loadWishlistStatus() {
        String id = user.getUid() + "_" + item.id;
        db.collection("wishlists").document(id)
                .get()
                .addOnSuccessListener(d -> {
                    isWishlisted = d.exists();
                    updateWishlistColor();
                });
    }

    private void toggleWishlist() {
        String id = user.getUid() + "_" + item.id;

        if (isWishlisted) {
            db.collection("wishlists").document(id).delete();
        } else {
            Map<String, Object> data = new HashMap<>();
            data.put("userId", user.getUid());
            data.put("itemId", item.id);
            data.put("createdAt", Timestamp.now());
            db.collection("wishlists").document(id).set(data);
        }

        isWishlisted = !isWishlisted;
        updateWishlistColor();
    }

    private void updateWishlistColor() {
        btnFavorite.setColorFilter(
                isWishlisted ? 0xFFFFD600 : 0xFFFFFFFF,
                PorterDuff.Mode.SRC_IN
        );
    }

    private void toast(String m) {
        Toast.makeText(this, m, Toast.LENGTH_SHORT).show();
    }

    private String format(Timestamp t) {
        if (t == null) return "-";
        return new SimpleDateFormat(
                "dd MMM yyyy HH:mm",
                Locale.getDefault()
        ).format(t.toDate());
    }
}
