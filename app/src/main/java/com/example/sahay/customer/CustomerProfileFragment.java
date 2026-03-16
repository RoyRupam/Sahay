package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.auth.LoginActivity;
import com.example.sahay.databinding.FragmentCustomerProfileBinding;
import com.google.firebase.auth.FirebaseAuth;

public class CustomerProfileFragment extends Fragment {
    FragmentCustomerProfileBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCustomerProfileBinding.inflate(inflater, container, false);

        binding.logoutContainer.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getContext(), LoginActivity.class));
            if(getActivity() != null) {
                getActivity().finishAffinity();
            }
        });

        return binding.getRoot();
    }
}