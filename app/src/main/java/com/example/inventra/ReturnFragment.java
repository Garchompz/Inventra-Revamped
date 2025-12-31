package com.example.inventra;

import android.content.Intent;
import android.os.Bundle;
import android.text.*;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.*;

import com.example.inventra.models.Item;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.*;

import java.util.*;

public class ReturnFragment extends Fragment {

    RecyclerView recyclerView;
    InventoryAdapter adapter;

    EditText edtSearch;
    TextView txtEmpty;

    FirebaseFirestore db;
    FirebaseUser user;

    List<Item> allBorrowed = new ArrayList<>();

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_return, container, false);

        recyclerView = v.findViewById(R.id.recyclerView);
        edtSearch = v.findViewById(R.id.edtSearch);
        txtEmpty = v.findViewById(R.id.txtEmpty);

        db = FirebaseFirestore.getInstance();
        user = FirebaseAuth.getInstance().getCurrentUser();

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new InventoryAdapter(new ArrayList<>());
        recyclerView.setAdapter(adapter);

        // klik ke item detail
        adapter.setOnItemClickListener(item -> {
            Intent i = new Intent(getActivity(), ItemDetailActivity.class);
            i.putExtra("ITEM_ID", item.id);
            startActivity(i);
        });

        loadBorrowedItems();
        setupSearch();

        return v;
    }

    // =================================
    // LOAD ITEM YANG DIPINJAM USER
    // =================================
    private void loadBorrowedItems() {

        if (user == null) return;

        db.collection("items")
                .whereEqualTo("status", "borrowed")
                .whereEqualTo("borrowedBy", user.getUid())
                .addSnapshotListener((snap, e) -> {

                    if (snap == null) return;

                    allBorrowed.clear();

                    for (DocumentSnapshot d : snap) {
                        Item item = d.toObject(Item.class);
                        if (item != null) {
                            item.id = d.getId();
                            allBorrowed.add(item);
                        }
                    }

                    applySearch();
                });
    }

    // =================================
    // SEARCH
    // =================================
    private void setupSearch() {
        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            @Override public void afterTextChanged(Editable s){}
            @Override
            public void onTextChanged(CharSequence s, int a, int b, int c) {
                applySearch();
            }
        });
    }

    private void applySearch() {

        String q = edtSearch.getText().toString().toLowerCase();
        List<Item> filtered = new ArrayList<>();

        for (Item i : allBorrowed) {
            if (i.name != null && i.name.toLowerCase().contains(q)) {
                filtered.add(i);
            }
        }

        adapter.setData(filtered);

        txtEmpty.setVisibility(
                filtered.isEmpty() ? View.VISIBLE : View.GONE
        );
    }
}
