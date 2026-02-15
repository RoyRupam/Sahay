package com.example.sahay.customer;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.sahay.R;
import com.example.sahay.databinding.FragmentCustomerBookingBinding;

public class CustomerBookingFragment extends Fragment {
    FragmentCustomerBookingBinding binding;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCustomerBookingBinding.inflate(inflater, container, false);

        binding.tabRequested.setSelected(true);

        binding.tabRequested.setOnClickListener(v -> selectTab(binding.tabRequested));
        binding.tabUpcoming.setOnClickListener(v -> selectTab(binding.tabUpcoming));
        binding.tabCompleted.setOnClickListener(v -> selectTab(binding.tabCompleted));

        return binding.getRoot();
    }

    private void selectTab(TextView selected) {

        binding.tabRequested.setSelected(false);
        binding.tabUpcoming.setSelected(false);
        binding.tabCompleted.setSelected(false);

        selected.setSelected(true);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;  // Prevent memory leak
    }
}