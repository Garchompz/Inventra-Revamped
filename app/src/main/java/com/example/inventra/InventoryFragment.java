package com.example.inventra;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventra.models.Item;
import com.google.android.material.button.MaterialButton;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;

public class InventoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private InventoryAdapter adapter;

    private EditText edtSearch;
    private TextView txtEmpty;
    private MaterialButton btnAll, btnAvailable, btnUnavailable;

    private String currentFilter = "all";

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_inventory, container, false);

        recyclerView = v.findViewById(R.id.recyclerView);
        edtSearch = v.findViewById(R.id.edtSearch);
        txtEmpty = v.findViewById(R.id.txtEmpty);

        btnAll = v.findViewById(R.id.btnAll);
        btnAvailable = v.findViewById(R.id.btnAvailable);
        btnUnavailable = v.findViewById(R.id.btnUnavailable);

        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new InventoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        adapter.setOnItemClickListener(item -> {
            Intent i = new Intent(requireActivity(), ItemDetailActivity.class);
            i.putExtra("ITEM_ID", item.id);
            startActivity(i);
        });

        setupSearch();
        setupFilter();
        loadInventory();

        setActiveButton(btnAll);
        return v;
    }

    // ===== LOAD INVENTORY (REALTIME) =====
    private void loadInventory() {
        FirebaseFirestore.getInstance()
                .collection("items")
                .addSnapshotListener((snap, e) -> {
                    if (!isAdded() || snap == null) return;

                    List<Item> temp = new ArrayList<>();
                    for (DocumentSnapshot d : snap) {
                        Item item = d.toObject(Item.class);
                        if (item != null) {
                            item.id = d.getId();
                            temp.add(item);
                        }
                    }

                    adapter.setData(temp);
                    applyFilter();
                });
    }

    // ===== SEARCH =====
    private void setupSearch() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            @Override public void afterTextChanged(Editable s){}
            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                applyFilter();
            }
        });
    }

    // ===== FILTER BUTTON =====
    private void setupFilter() {
        btnAll.setOnClickListener(v -> {
            currentFilter = "all";
            setActiveButton(btnAll);
            applyFilter();
        });

        btnAvailable.setOnClickListener(v -> {
            currentFilter = "available";
            setActiveButton(btnAvailable);
            applyFilter();
        });

        btnUnavailable.setOnClickListener(v -> {
            currentFilter = "unavailable";
            setActiveButton(btnUnavailable);
            applyFilter();
        });
    }

    // ===== APPLY FILTER =====
    private void applyFilter() {
        adapter.filter(edtSearch.getText().toString().trim(), currentFilter);
        txtEmpty.setVisibility(adapter.getItemCount() == 0 ? View.VISIBLE : View.GONE);
    }

    // ===== BUTTON UI =====
    private void setActiveButton(MaterialButton active) {
        resetButton(btnAll);
        resetButton(btnAvailable);
        resetButton(btnUnavailable);

        active.setBackgroundTintList(requireContext().getColorStateList(R.color.primaryPurple));
        active.setTextColor(requireContext().getColor(android.R.color.white));
        active.setStrokeWidth(0);

        active.animate().scaleX(1.08f).scaleY(1.08f).setDuration(150).start();
    }

    private void resetButton(MaterialButton btn) {
        btn.setBackgroundTintList(requireContext().getColorStateList(android.R.color.transparent));
        btn.setTextColor(requireContext().getColor(R.color.primaryPurple));
        btn.setStrokeWidth(2);
        btn.setStrokeColorResource(R.color.primaryPurple);

        btn.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
    }
}
