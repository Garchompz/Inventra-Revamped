package com.example.inventra;

import android.view.*;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.inventra.models.Item;

import java.util.ArrayList;
import java.util.List;

public class DamageItemAdapter
        extends RecyclerView.Adapter<DamageItemAdapter.VH> {

    public interface OnItemClick {
        void onClick(Item item);
    }

    private final List<Item> list = new ArrayList<>();
    private final OnItemClick listener;

    public DamageItemAdapter(OnItemClick l) {
        this.listener = l;
    }

    public void setData(List<Item> items) {
        list.clear();
        list.addAll(items);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        return new VH(LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_damage, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {

        Item item = list.get(position);

        h.txtName.setText(item.name);
        h.txtCategory.setText(item.category);
        h.txtItemId.setText("ID: " + item.id);
        h.txtStatus.setText(item.status);

        Glide.with(h.itemView.getContext())
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_item)
                .into(h.imgItem);

        if ("borrowed".equals(item.status)) {
            h.txtStatus.setTextColor(0xFFC62828);
        } else if ("unavailable".equals(item.status)) {
            h.txtStatus.setTextColor(0xFF9E9E9E);
        } else {
            h.txtStatus.setTextColor(0xFF2E7D32);
        }

        h.itemView.setOnClickListener(v -> listener.onClick(item));
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        ImageView imgItem;
        TextView txtName, txtCategory, txtItemId, txtStatus;

        VH(View v) {
            super(v);
            imgItem = v.findViewById(R.id.imgItem);
            txtName = v.findViewById(R.id.txtName);
            txtCategory = v.findViewById(R.id.txtCategory);
            txtItemId = v.findViewById(R.id.txtItemId);
            txtStatus = v.findViewById(R.id.txtStatus);
        }
    }
}
