package com.example.sahay.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.adapters.CompletedBookingAdapter;
import com.example.sahay.databinding.FragmentAdminBookingBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CompletedBooking;
import com.example.sahay.utils.BookingStatus;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AdminBookingFragment extends Fragment {

    private FragmentAdminBookingBinding binding;
    private FirebaseFirestore db;
    private List<CompletedBooking> completedBookingsList = new ArrayList<>();
    private CompletedBookingAdapter adapter;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminBookingBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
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

        setupRecyclerView();
        fetchCompletedBookings();
    }

    private void setupRecyclerView() {
        adapter = new CompletedBookingAdapter(completedBookingsList);
        binding.completedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.completedBookingsRecyclerView.setAdapter(adapter);
    }

    private void fetchCompletedBookings() {
        db.collection("bookings")
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) return;
                    completedBookingsList.clear();
                    
                    if (queryDocumentSnapshots.isEmpty()) {
                        adapter.notifyDataSetChanged();
                        return;
                    }

                    final int total = queryDocumentSnapshots.size();
                    final int[] processed = {0};

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        fetchFullDetails(booking, total, processed);
                    }
                })
                .addOnFailureListener(e -> {
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchFullDetails(BookingModel booking, int total, int[] processed) {
        // Fetch Service Name
        db.collection("services").document(booking.getServiceId()).get()
                .addOnSuccessListener(serviceDoc -> {
                    String serviceName = serviceDoc.getString("name");

                    // Fetch Customer Name and Image
                    db.collection("customers").document(booking.getCustomerId()).get()
                            .addOnSuccessListener(customerDoc -> {
                                String customerName = customerDoc.getString("name");
                                String customerImage = customerDoc.getString("profileImage");

                                // Fetch Helper Name and Image
                                db.collection("helpers").document(booking.getHelperId()).get()
                                        .addOnSuccessListener(helperDoc -> {
                                            String helperName = helperDoc.getString("name");
                                            String helperImage = helperDoc.getString("profileImage");

                                            CompletedBooking completed = new CompletedBooking(
                                                    booking.getBookingId(),
                                                    serviceName != null ? serviceName.toUpperCase() : "SERVICE",
                                                    String.format(Locale.getDefault(), "₹%.0f", booking.getTotalAmount()),
                                                    helperName,
                                                    customerName,
                                                    booking.getCreatedAt(), // Using createdAt as completion date placeholder
                                                    helperImage,
                                                    customerImage
                                            );

                                            completedBookingsList.add(completed);
                                            checkProgress(total, processed);
                                        });
                            });
                });
    }

    private void checkProgress(int total, int[] processed) {
        processed[0]++;
        if (processed[0] == total) {
            adapter.notifyDataSetChanged();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
