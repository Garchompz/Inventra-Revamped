package com.example.inventra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventra.models.BorrowLog;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.VH> {

    private final List<BorrowLog> original = new ArrayList<>();
    private final List<BorrowLog> filtered = new ArrayList<>();

    // ================= SET DATA =================
    public void setData(List<BorrowLog> list) {
        original.clear();
        original.addAll(list);

        filtered.clear();
        filtered.addAll(list);

        notifyDataSetChanged();
    }

    // ================= SEARCH FILTER (🔥 FIX ERROR) =================
    public void filter(String q) {

        filtered.clear();

        if (q == null || q.trim().isEmpty()) {
            filtered.addAll(original);
        } else {
            String query = q.toLowerCase(Locale.getDefault());

            for (BorrowLog b : original) {
                if (b.itemName != null &&
                        b.itemName.toLowerCase(Locale.getDefault())
                                .contains(query)) {
                    filtered.add(b);
                }
            }
        }

        notifyDataSetChanged();
    }

    // ================= ADAPTER =================
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_history, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        BorrowLog b = filtered.get(position);

        // ===== ITEM =====
        h.txtItemName.setText(
                b.itemName != null && !b.itemName.isEmpty()
                        ? b.itemName
                        : "-"
        );

        h.txtCategory.setText(
                b.category != null && !b.category.isEmpty()
                        ? b.category
                        : "-"
        );

        // ===== USER =====
        String userText;
        if (b.username != null && !b.username.isEmpty()) {
            userText = b.username; // EMAIL
        } else if (b.userId != null && !b.userId.isEmpty()) {
            userText = b.userId;   // UID fallback
        } else {
            userText = "-";
        }
        h.txtUser.setText("User: " + userText);

        // ===== DATE =====
        h.txtBorrowDate.setText("Borrow: " + format(b.borrowDate));

        if ("returned".equals(b.status)) {
            h.txtStatus.setText("RETURNED");
            h.txtStatus.setTextColor(0xFF2E7D32);
            h.txtReturnDate.setText(
                    "Returned: " + format(b.returnDate)
            );
        } else {
            h.txtStatus.setText("BORROWED");
            h.txtStatus.setTextColor(0xFFC62828);
            h.txtReturnDate.setText(
                    "Return plan: " + format(b.returnDate)
            );
        }

        // ===== IMAGE =====
        if (b.itemImage != null && !b.itemImage.isEmpty()) {
            Glide.with(h.itemView.getContext())
                    .load(b.itemImage)
                    .placeholder(R.drawable.ic_item)
                    .error(R.drawable.ic_item)
                    .into(h.img);
        } else {
            h.img.setImageResource(R.drawable.ic_item);
        }
    }

    @Override
    public int getItemCount() {
        return filtered.size();
    }

    // ================= DATE FORMAT =================
    private String format(Timestamp t) {
        if (t == null) return "-";
        return new SimpleDateFormat(
                "dd MMM yyyy HH:mm",
                Locale.getDefault()
        ).format(t.toDate());
    }

    // ================= VIEW HOLDER =================
    static class VH extends RecyclerView.ViewHolder {

        ImageView img;
        TextView txtItemName, txtCategory, txtUser;
        TextView txtBorrowDate, txtReturnDate, txtStatus;

        VH(View v) {
            super(v);
            img = v.findViewById(R.id.imgItem);
            txtItemName = v.findViewById(R.id.txtItemName);
            txtCategory = v.findViewById(R.id.txtCategory);
            txtUser = v.findViewById(R.id.txtUser);
            txtBorrowDate = v.findViewById(R.id.txtBorrowDate);
            txtReturnDate = v.findViewById(R.id.txtReturnDate);
            txtStatus = v.findViewById(R.id.txtStatus);
        }
    }
}
