package com.example.inventra;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.example.inventra.models.Item;
import com.google.firebase.firestore.*;

import java.util.*;

public class DamageFragment extends Fragment {

    RecyclerView recyclerView;
    DamageItemAdapter adapter;
    FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_damage, container, false);

        recyclerView = v.findViewById(R.id.recyclerItems);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DamageItemAdapter(this::showDamageDialog);
        recyclerView.setAdapter(adapter);

        db = FirebaseFirestore.getInstance();
        loadItems();

        return v;
    }

    private void loadItems() {
        db.collection("items")
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;

                    List<Item> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap) {
                        Item i = d.toObject(Item.class);
                        if (i != null) {
                            i.id = d.getId();
                            list.add(i);
                        }
                    }
                    adapter.setData(list);
                });
    }

    private void showDamageDialog(Item item) {

        View view = LayoutInflater.from(getContext())
                .inflate(R.layout.dialog_damage, null);

        TextView txtTitle = view.findViewById(R.id.txtTitle);
        EditText edtReason = view.findViewById(R.id.edtDescription);

        txtTitle.setText(item.name);
        edtReason.setText(item.damageReason);

        AlertDialog dialog = new AlertDialog.Builder(getContext())
                .setView(view)
                .setPositiveButton("Set Unavailable", null)
                .setNegativeButton("Set Available", null)
                .setNeutralButton("Cancel", null)
                .create();

        dialog.show();

        // ❌ JIKA BORROWED → ADMIN TIDAK BISA APA-APA
        if ("borrowed".equals(item.status)) {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setEnabled(false);
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setEnabled(false);

            Toast.makeText(
                    getContext(),
                    "Item is currently borrowed",
                    Toast.LENGTH_SHORT
            ).show();
            return;
        }

        dialog.getButton(AlertDialog.BUTTON_POSITIVE)
                .setOnClickListener(v -> {

                    String reason = edtReason.getText().toString().trim();
                    if (reason.isEmpty()) {
                        Toast.makeText(
                                getContext(),
                                "Damage reason required",
                                Toast.LENGTH_SHORT
                        ).show();
                        return;
                    }

                    updateItem(item.id, "unavailable", reason);
                    dialog.dismiss();
                });

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE)
                .setOnClickListener(v -> {
                    updateItem(item.id, "available", null);
                    dialog.dismiss();
                });
    }

    private void updateItem(String id, String status, String reason) {
        db.collection("items").document(id)
                .update(
                        "status", status,
                        "damageReason", reason
                );
    }
}
