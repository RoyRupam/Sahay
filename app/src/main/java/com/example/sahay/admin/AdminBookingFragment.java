package com.example.sahay.admin;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.adapters.CompletedBookingAdapter;
import com.example.sahay.databinding.FragmentAdminBookingBinding;
import com.example.sahay.models.CompletedBooking;

import java.util.ArrayList;
import java.util.List;

public class AdminBookingFragment extends Fragment {

    private FragmentAdminBookingBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Setup Filter Button
        binding.filterButton.setOnClickListener(v -> {
            if (binding.filterOptionsScrollView.getVisibility() == View.VISIBLE) {
                binding.filterOptionsScrollView.setVisibility(View.GONE);
            } else {
                binding.filterOptionsScrollView.setVisibility(View.VISIBLE);
            }
        });

        // Populate Recent Completions
        populateRecentCompletions();
    }

    private void populateRecentCompletions() {
        binding.completedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        List<CompletedBooking> completedBookings = new ArrayList<>();
        completedBookings.add(new CompletedBooking("DEEP CLEANING", "₹2,499", "Sunita Sharma", "Rahul Verma", "12 Oct 2023, 04:30 PM", R.drawable.ic_launcher_background, R.drawable.ic_launcher_background));
        completedBookings.add(new CompletedBooking("MAID SERVICE", "₹600", "Anita Devi", "Priya Singh", "11 Oct 2023, 10:15 AM", R.drawable.ic_launcher_background, R.drawable.ic_launcher_background));
        completedBookings.add(new CompletedBooking("COOKING", "₹1,200", "Rajesh Kumar", "Vikram Mehta", "10 Oct 2023, 08:00 PM", R.drawable.ic_launcher_background, R.drawable.ic_launcher_background));
        completedBookings.add(new CompletedBooking("DEEP CLEANING", "₹850", "Sanjay Pal", "Isha Goel", "10 Oct 2023, 01:20 PM", R.drawable.ic_launcher_background, R.drawable.ic_launcher_background));

        CompletedBookingAdapter adapter = new CompletedBookingAdapter(completedBookings);
        binding.completedBookingsRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
