package com.example.sahay.customer;

import android.os.Bundle;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.example.sahay.R;
import com.example.sahay.adapters.BookingAdapter;
import com.example.sahay.databinding.FragmentCustomerBookingBinding;
import com.example.sahay.models.Booking;

import java.util.ArrayList;
import java.util.List;

public class CustomerBookingFragment extends Fragment {
    FragmentCustomerBookingBinding binding;
    private String currentTab = "REQUESTED";
    List<Booking> bookingList = new ArrayList<>();
    BookingAdapter adapter;

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentCustomerBookingBinding.inflate(inflater, container, false);

        binding.tabRequested.setSelected(true);

        binding.tabRequested.setOnClickListener(v -> selectTab(binding.tabRequested));
        binding.tabUpcoming.setOnClickListener(v -> selectTab(binding.tabUpcoming));
        binding.tabCompleted.setOnClickListener(v -> selectTab(binding.tabCompleted));

        bookingList.add(new Booking(
                "Evening Cooking",
                "Tomorrow, 18 Oct",
                "06:00 PM - 08:00 PM",
                "Pending"));

        bookingList.add(new Booking(
                "Deep Cleaning",
                "Sat, 20 Oct",
                "10:00 AM onwards",
                "Pending"));

        binding.requestedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookingAdapter(bookingList);
        binding.requestedBookingsRecyclerView.setAdapter(adapter);

        return binding.getRoot();
    }

    private void selectTab(TextView selected) {

        binding.tabRequested.setSelected(false);
        binding.tabUpcoming.setSelected(false);
        binding.tabCompleted.setSelected(false);

        selected.setSelected(true);

        if (selected == binding.tabRequested) {
            currentTab = "REQUESTED";
            binding.topLabel.setText("AWAITING CONFIRMATION");
            updateBookings("PENDING");
        }

        else if (selected == binding.tabUpcoming) {
            currentTab = "UPCOMING";
            binding.topLabel.setText("UPCOMING BOOKINGS");
            updateBookings("CONFIRMED");
        }

        else if (selected == binding.tabCompleted) {
            currentTab = "COMPLETED";
            binding.topLabel.setText("COMPLETED BOOKINGS");
            updateBookings("COMPLETED");
        }
    }
    private void updateBookings(String status) {

        for (Booking booking : bookingList) {
            booking.setStatus(status);
        }

        adapter.notifyDataSetChanged();
    }


    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;  // Prevent memory leak
    }
}