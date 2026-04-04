package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.auth.LoginActivity;
import com.example.sahay.databinding.FragmentAdminSettingBinding;
import com.example.sahay.profile_settings.AboutUsActivity;
import com.example.sahay.profile_settings.ManageServicesActivity;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.profile_settings.ReviewFeedbackActivity;
import com.google.firebase.auth.FirebaseAuth;

public class AdminSettingFragment extends Fragment {
    FragmentAdminSettingBinding binding;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminSettingBinding.inflate(inflater, container, false);

        binding.manageServiceLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ManageServicesActivity.class));
        });

        binding.notificationsLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), NotificationActivity.class));
        });

        binding.reviewFeedbackLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ReviewFeedbackActivity.class));
        });

        binding.aboutUsLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AboutUsActivity.class));
        });


        binding.logoutContainer.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getContext(), LoginActivity.class));
            getActivity().finishAffinity();
        });

        return binding.getRoot();
    }
}