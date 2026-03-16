package com.example.sahay.helper;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.auth.LoginActivity;
import com.example.sahay.databinding.FragmentHelperProfileBinding;
import com.google.firebase.auth.FirebaseAuth;

public class HelperProfileFragment extends Fragment {
    FragmentHelperProfileBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHelperProfileBinding.inflate(inflater, container, false);

        binding.logoutContainer.setOnClickListener(v -> {
            // Clear SharedPreferences
            SharedPreferences prefs = getActivity().getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Sign out from Firebase
            FirebaseAuth.getInstance().signOut();

            // Navigate to Login
            startActivity(new Intent(getContext(), LoginActivity.class));
            if (getActivity() != null) {
                getActivity().finishAffinity();
            }
        });

        return binding.getRoot();
    }
}
