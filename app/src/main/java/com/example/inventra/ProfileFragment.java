package com.example.inventra;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.fragment.app.Fragment;

import com.google.firebase.auth.FirebaseAuth;

public class ProfileFragment extends Fragment {

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        View v = inflater.inflate(R.layout.fragment_profile, container, false);

        SharedPreferences sp =
                requireActivity().getSharedPreferences("USER", Context.MODE_PRIVATE);

        TextView txtName = v.findViewById(R.id.txtName);
        TextView txtEmail = v.findViewById(R.id.txtEmail);

        txtName.setText(sp.getString("name", "-"));
        txtEmail.setText(sp.getString("email", "-"));

        View btnWishlist = v.findViewById(R.id.menuWishlist);

        if (btnWishlist != null) {
            btnWishlist.setOnClickListener(view -> {
                android.widget.Toast.makeText(requireContext(), "Feature Coming Soon!", android.widget.Toast.LENGTH_SHORT).show();
            });
        }

        View btnPersonalHistory = v.findViewById(R.id.menuHistory);

        if (btnPersonalHistory != null) {
            btnPersonalHistory.setOnClickListener(view -> {
                android.widget.Toast.makeText(requireContext(), "Feature Coming Soon!", android.widget.Toast.LENGTH_SHORT).show();
            });
        }

        View btnNotifications = v.findViewById(R.id.menuNotification);

        if (btnNotifications != null) {
            btnNotifications.setOnClickListener(view -> {
                requireActivity().getSupportFragmentManager()
                        .beginTransaction()
                        .replace(R.id.fragmentContainer, new NotificationFragment()) // IMPORTANT: Check container ID below
                        .addToBackStack(null) // This makes the "Back" button return to Profile
                        .commit();
            });
        }

        v.findViewById(R.id.btnLogout).setOnClickListener(x -> {
            FirebaseAuth.getInstance().signOut();
            sp.edit().clear().apply();

            startActivity(new Intent(getActivity(), LoginActivity.class));
            requireActivity().finish();
        });

        return v;
    }
}
