package com.example.sahay.auth;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.databinding.FragmentHelperRegistration1Binding;

public class HelperRegistration1Fragment extends Fragment {
    private FragmentHelperRegistration1Binding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHelperRegistration1Binding.inflate(inflater, container, false);
        return binding.getRoot();
    }
}