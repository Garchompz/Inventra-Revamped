package com.example.inventra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventra.models.Item;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class InventoryAdapter extends RecyclerView.Adapter<InventoryAdapter.VH> {

    // ======================
    // CLICK LISTENER
    // ======================
    public interface OnItemClickListener {
        void onClick(Item item);
    }

    private OnItemClickListener listener;

    public void setOnItemClickListener(OnItemClickListener l) {
        this.listener = l;
    }

    // ======================
    // DATA
    // ======================
    private final List<Item> original = new ArrayList<>();
    private final List<Item> filtered = new ArrayList<>();

    public InventoryAdapter(List<Item> initial) {
        if (initial != null) {
            original.addAll(initial);
            filtered.addAll(initial);
        }
    }

    // ======================
    // UPDATE DATA
    // ======================
    public void setData(List<Item> newList) {
        original.clear();
        filtered.clear();

        if (newList != null) {
            original.addAll(newList);
            filtered.addAll(newList);
        }
        notifyDataSetChanged();
    }

    // ======================
    // ADAPTER
    // ======================
    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        Item item = filtered.get(position);

        // ===== BASIC DATA =====
        h.txtName.setText(item.name != null ? item.name : "-");
        h.txtCategory.setText(item.category != null ? item.category : "-");

        Glide.with(h.itemView.getContext())
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_item)
                .into(h.img);

        // ===== RESET STATE =====
        h.layoutBorrow.setVisibility(View.GONE);

        // ===== STATUS DISPLAY (TIDAK DIABU-ABUKAN) =====
        if ("available".equals(item.status)) {

            h.txtStatus.setText("Available");
            h.txtStatus.setTextColor(0xFF2E7D32); // hijau

        } else if ("borrowed".equals(item.status)) {

            h.txtStatus.setText("Borrowed");
            h.txtStatus.setTextColor(0xFFC62828); // merah
            h.layoutBorrow.setVisibility(View.VISIBLE);

            h.txtBorrowDate.setText(
                    "Borrowed: " + formatDate(item.borrowDate)
            );
            h.txtReturnDate.setText(
                    "Return: " + formatDate(item.returnDate)
            );

        } else if ("unavailable".equals(item.status)) {

            h.txtStatus.setText("Unavailable");
            h.txtStatus.setTextColor(0xFF9E9E9E); // abu TEXT SAJA
        }

        // ===== CLICK ITEM =====
        h.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onClick(item);
        });
    }

    @Override
    public int getItemCount() {
        return filtered.size();
    }

    // ======================
    // FILTER (SEARCH + STATUS)
    // ======================
    public void filter(String query, String status) {

        filtered.clear();
        String q = query == null ? "" : query.toLowerCase();

        for (Item i : original) {

            boolean matchName =
                    i.name != null &&
                            i.name.toLowerCase().contains(q);

            boolean matchStatus;

            if ("all".equals(status)) {
                matchStatus = true;

            } else if ("available".equals(status)) {
                matchStatus = "available".equals(i.status);

            } else if ("unavailable".equals(status)) {
                // 🔥 borrowed MASUK unavailable
                matchStatus =
                        "unavailable".equals(i.status) ||
                                "borrowed".equals(i.status);

            } else {
                matchStatus = false;
            }

            if (matchName && matchStatus) {
                filtered.add(i);
            }
        }

        notifyDataSetChanged();
    }

    // ======================
    // DATE FORMAT
    // ======================
    private String formatDate(Timestamp ts) {
        if (ts == null) return "-";
        return new SimpleDateFormat(
                "dd MMM yyyy HH:mm",
                Locale.getDefault()
        ).format(ts.toDate());
    }

    // ======================
    // VIEW HOLDER
    // ======================
    static class VH extends RecyclerView.ViewHolder {

        ImageView img;
        TextView txtName, txtCategory, txtStatus;
        TextView txtBorrowDate, txtReturnDate;
        LinearLayout layoutBorrow;

        VH(View v) {
            super(v);
            img = v.findViewById(R.id.imgItem);
            txtName = v.findViewById(R.id.txtItemName);
            txtCategory = v.findViewById(R.id.txtCategory);
            txtStatus = v.findViewById(R.id.txtStatus);
            layoutBorrow = v.findViewById(R.id.layoutBorrowInfo);
            txtBorrowDate = v.findViewById(R.id.txtBorrowDate);
            txtReturnDate = v.findViewById(R.id.txtReturnDate);
        }
    }
}
