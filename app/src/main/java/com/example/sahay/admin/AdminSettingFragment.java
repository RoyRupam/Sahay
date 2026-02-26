package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.databinding.FragmentAdminSettingBinding;

public class AdminSettingFragment extends Fragment {
    FragmentAdminSettingBinding binding;
    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminSettingBinding.inflate(inflater, container, false);

        binding.manageServiceContainer.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ManageServicesActivity.class));
        });


        return binding.getRoot();
    }
}