package com.example.sahay.customer;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.auth.LoginActivity;
import com.example.sahay.databinding.FragmentCustomerProfileBinding;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.profile_settings.AboutUsActivity;
import com.example.sahay.profile_settings.BookingHistoryActivity;
import com.example.sahay.profile_settings.EditProfileActivity;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class CustomerProfileFragment extends Fragment {
    private FragmentCustomerProfileBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCustomerProfileBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fetchUserProfile();

        binding.editProfileLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), EditProfileActivity.class));
        });

        binding.myBookingsLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), BookingHistoryActivity.class));
        });

        binding.notificationsLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), NotificationActivity.class));
        });

        binding.aboutUsLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), AboutUsActivity.class));
        });

        binding.logoutContainer.setOnClickListener(v -> {
            // Clear SharedPreferences
            SharedPreferences prefs = getActivity().getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
            prefs.edit().clear().apply();

            // Sign out from Firebase
            mAuth.signOut();

            // Navigate to Login
            startActivity(new Intent(getContext(), LoginActivity.class));
            if (getActivity() != null) {
                getActivity().finishAffinity();
            }
        });
    }

    private void fetchUserProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            loader.show();
            db.collection("customers").document(currentUser.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        loader.dismiss();
                        if (binding == null) return;
                        if (documentSnapshot.exists()) {
                            CustomerModel customer = documentSnapshot.toObject(CustomerModel.class);
                            if (customer != null) {
                                binding.userName.setText(customer.getName());
                                binding.userEmail.setText(customer.getEmail());
                                Glide.with(this)
                                        .load(customer.getProfileImage())
                                        .placeholder(R.drawable.profile_placeholder)
                                        .into(binding.profileImage);
                            }
                        }
                    })
                    .addOnFailureListener(e -> {
                        loader.dismiss();
                    });
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchUserProfile();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
