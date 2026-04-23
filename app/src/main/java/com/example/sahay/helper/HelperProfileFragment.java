package com.example.sahay.helper;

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
import com.example.sahay.databinding.FragmentHelperProfileBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.profile_settings.AboutUsActivity;
import com.example.sahay.profile_settings.BookingHistoryActivity;
import com.example.sahay.profile_settings.EditJobDetailsActivity;
import com.example.sahay.profile_settings.EditProfileActivity;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class HelperProfileFragment extends Fragment {
    private FragmentHelperProfileBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHelperProfileBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fetchHelperProfile();

        binding.editProfileLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), EditProfileActivity.class));
        });

        binding.editJobDetailsLayout.setOnClickListener(v -> {
            startActivity(new Intent(getContext(), EditJobDetailsActivity.class));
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

    private void fetchHelperProfile() {
        FirebaseUser currentUser = mAuth.getCurrentUser();
        if (currentUser != null) {
            loader.show();
            db.collection("helpers").document(currentUser.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        loader.dismiss();
                        if (binding == null) return;
                        if (documentSnapshot.exists()) {
                            HelperModel helper = documentSnapshot.toObject(HelperModel.class);
                            if (helper != null) {
                                binding.userName.setText(helper.getName());
                                binding.userEmail.setText(helper.getEmail());
                                Glide.with(this)
                                        .load(helper.getProfileImage())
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
        fetchHelperProfile();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
