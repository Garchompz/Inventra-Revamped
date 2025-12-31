package com.example.inventra;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventra.models.NotificationItem;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.*;
import com.example.inventra.utils.NotificationHelper;
import com.google.firebase.firestore.FirebaseFirestore;


import java.util.ArrayList;
import java.util.List;

public class NotificationFragment extends Fragment {

    RecyclerView rv;
    NotificationAdapter adapter;

    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_notification, container, false);

        rv = v.findViewById(R.id.rvNotification);
        rv.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new NotificationAdapter();
        rv.setAdapter(adapter);

        NotificationHelper.checkReturnReminder(
                NotificationFragment.this.getContext(),
                FirebaseFirestore.getInstance(),
                FirebaseAuth.getInstance().getUid()
        );

        loadNotifications();

        return v;
    }


    private void loadNotifications() {

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        FirebaseFirestore.getInstance()
                .collection("notifications")
                .whereEqualTo("userId", uid)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snap, e) -> {
                    if (snap == null) return;

                    List<NotificationItem> list = new ArrayList<>();
                    for (DocumentSnapshot d : snap) {
                        NotificationItem n =
                                d.toObject(NotificationItem.class);
                        if (n != null) {
                            n.id = d.getId();
                            list.add(n);
                        }
                    }
                    adapter.setData(list);
                });
    }
}
