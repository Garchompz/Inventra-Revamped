package com.example.inventra;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class HomeFragment extends Fragment {

    View cardInventory, cardReturn, cardHistory, cardDamage, cardNotification;
    TextView txtUserName;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_home, container, false);

        SharedPreferences sp =
                requireActivity().getSharedPreferences("USER", Context.MODE_PRIVATE);

        String name = sp.getString("name", "User");
        String role = sp.getString("role", "student"); // DEFAULT STUDENT

        txtUserName = v.findViewById(R.id.txtUserName);
        txtUserName.setText(name);

        cardInventory = v.findViewById(R.id.cardInventory);
        cardReturn = v.findViewById(R.id.cardReturn);
        cardHistory = v.findViewById(R.id.cardHistory);
        cardDamage = v.findViewById(R.id.cardDamage);
        cardNotification = v.findViewById(R.id.cardNotification);

        setupMenu(role);
        setupClick();

        return v;
    }

    private void setupMenu(String role) {

        // hide all first
        cardInventory.setVisibility(View.GONE);
        cardReturn.setVisibility(View.GONE);
        cardHistory.setVisibility(View.GONE);
        cardDamage.setVisibility(View.GONE);
        cardNotification.setVisibility(View.GONE);

        if (role.equalsIgnoreCase("student")) {

            cardInventory.setVisibility(View.VISIBLE);
            cardReturn.setVisibility(View.VISIBLE);
            cardNotification.setVisibility(View.VISIBLE);

        } else { // admin

            cardInventory.setVisibility(View.VISIBLE);
            cardReturn.setVisibility(View.VISIBLE);
            cardHistory.setVisibility(View.VISIBLE);
            cardDamage.setVisibility(View.VISIBLE);
            cardNotification.setVisibility(View.VISIBLE);
        }
    }

    private void setupClick() {

        cardInventory.setOnClickListener(v ->
                openFragment(new InventoryFragment()));

        cardReturn.setOnClickListener(v ->
                openFragment(new ReturnFragment()));

        cardHistory.setOnClickListener(v ->
                openFragment(new HistoryFragment()));

        cardDamage.setOnClickListener(v ->
                openFragment(new DamageFragment()));

        cardNotification.setOnClickListener(v ->
                openFragment(new NotificationFragment()));
    }

    private void openFragment(Fragment fragment) {
        ((MainActivity) requireActivity()).openFragment(fragment);
    }
}
