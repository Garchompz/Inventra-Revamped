package com.example.inventra;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventra.models.NotificationItem;
import com.google.android.material.card.MaterialCardView;
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NotificationAdapter
        extends RecyclerView.Adapter<NotificationAdapter.VH> {

    private final List<NotificationItem> list = new ArrayList<>();

    public void setData(List<NotificationItem> data) {
        list.clear();
        if (data != null) list.addAll(data);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup p, int v) {
        return new VH(LayoutInflater.from(p.getContext())
                .inflate(R.layout.item_notification, p, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int i) {

        NotificationItem n = list.get(i);

        h.txtTitle.setText(n.title != null ? n.title : "-");
        h.txtMessage.setText(n.message != null ? n.message : "-");
        h.txtTime.setText(format(n.createdAt));

        // ===== BACKGROUND BY TYPE =====
        switch (n.type) {

            case "borrow":
                h.card.setCardBackgroundColor(0xFFEDE7F6); // ungu muda
                break;

            case "return":
                h.card.setCardBackgroundColor(0xFFE8F5E9); // hijau muda
                break;

            case "reminder_day":
                h.card.setCardBackgroundColor(0xFFFFFDE7); // kuning
                break;

            case "reminder_hour":
                h.card.setCardBackgroundColor(0xFFFFEBEE); // merah muda
                break;

            case "damage":
                h.card.setCardBackgroundColor(0xFFF3E5F5);
                break;

            default:
                h.card.setCardBackgroundColor(0xFFFFFFFF);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    private String format(Timestamp t) {
        if (t == null) return "-";
        return new SimpleDateFormat(
                "dd MMM yyyy HH:mm",
                Locale.getDefault()
        ).format(t.toDate());
    }

    static class VH extends RecyclerView.ViewHolder {

        MaterialCardView card;
        TextView txtTitle, txtMessage, txtTime;

        VH(View v) {
            super(v);
            card = v.findViewById(R.id.cardRoot);
            txtTitle = v.findViewById(R.id.txtTitle);
            txtMessage = v.findViewById(R.id.txtMessage);
            txtTime = v.findViewById(R.id.txtTime);
        }
    }
}
