package com.example.inventra;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventra.models.BorrowLog;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;

import java.util.ArrayList;
import java.util.List;

public class HistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private EditText edtSearch;
    private HistoryAdapter adapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_history, container, false);

        recyclerView = v.findViewById(R.id.recyclerView);
        edtSearch = v.findViewById(R.id.edtSearch);

        adapter = new HistoryAdapter();

        recyclerView.setLayoutManager(
                new LinearLayoutManager(getContext())
        );
        recyclerView.setAdapter(adapter);

        loadHistory();
        setupSearch();

        return v;
    }

    // ================= LOAD HISTORY (REALTIME) =================
    private void loadHistory() {

        FirebaseFirestore.getInstance()
                .collection("borrow_logs")
                .orderBy("borrowDate", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {

                    if (snap == null) return;

                    List<BorrowLog> list = new ArrayList<>();

                    for (DocumentSnapshot d : snap.getDocuments()) {
                        BorrowLog log = d.toObject(BorrowLog.class);
                        if (log != null) {
                            list.add(log);
                        }
                    }

                    adapter.setData(list);
                });
    }

    // ================= SEARCH =================
    private void setupSearch() {

        edtSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void afterTextChanged(Editable s) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                adapter.filter(s.toString());
            }
        });
    }
}
