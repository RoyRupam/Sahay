package com.example.sahay.booking;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.adapters.BookingAdapter;
import com.example.sahay.databinding.FragmentBookingBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.BookingStatus;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookingFragment extends Fragment {
    private FragmentBookingBinding binding;
    private final List<BookingModel> bookingList = new ArrayList<>();
    private BookingAdapter adapter;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentFilterStatus = BookingStatus.PENDING.getValue();
    private String userRole = null;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBookingBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        
        setupRecyclerView();
        setupTabs();

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        fetchUserRoleAndBookings();
    }

    private void setupRecyclerView() {
        binding.bookingsRecyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        adapter = new BookingAdapter(bookingList);
        binding.bookingsRecyclerView.setAdapter(adapter);
    }

    private void setupTabs() {
        binding.tabRequested.setSelected(true);

        binding.tabRequested.setOnClickListener(v -> selectTab(binding.tabRequested, BookingStatus.PENDING.getValue(), "AWAITING CONFIRMATION"));
        binding.tabUpcoming.setOnClickListener(v -> selectTab(binding.tabUpcoming, BookingStatus.CONFIRMED.getValue(), "UPCOMING BOOKINGS"));
        binding.tabCompleted.setOnClickListener(v -> selectTab(binding.tabCompleted, BookingStatus.COMPLETED.getValue(), "COMPLETED BOOKINGS"));
    }

    private void selectTab(TextView selected, String status, String label) {
        binding.tabRequested.setSelected(false);
        binding.tabUpcoming.setSelected(false);
        binding.tabCompleted.setSelected(false);

        selected.setSelected(true);
        binding.topLabel.setText(label);

        if(status.equals(BookingStatus.PENDING.getValue())) {
            binding.infoBanner.setVisibility(View.VISIBLE);
        } else {
            binding.infoBanner.setVisibility(View.GONE);
        }
        
        currentFilterStatus = status;
        fetchBookings();
    }

    private void fetchUserRoleAndBookings() {
        if (mAuth.getCurrentUser() == null) return;

        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        fetchBookings();
                    } else {
                        Toast.makeText(getContext(), "User profile not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Error fetching role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchBookings() {
        if (mAuth.getCurrentUser() == null || userRole == null) return;

        String userId = mAuth.getCurrentUser().getUid();

        if (userRole.equals("helper") && currentFilterStatus.equals(BookingStatus.PENDING.getValue())) {
            fetchAvailableRequestsForHelper(userId);
        } else {
            fetchStandardBookings(userId);
        }
    }

    private void fetchStandardBookings(String userId) {
        String idField = userRole.equals("helper") ? "helperId" : "customerId";

        db.collection("bookings")
                .whereEqualTo(idField, userId)
                .whereEqualTo("status", currentFilterStatus)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (isAdded() && task.isSuccessful()) {
                        bookingList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            bookingList.add(document.toObject(BookingModel.class));
                        }
                        updateUI();
                    }
                });
    }

    private void fetchAvailableRequestsForHelper(String helperId) {
        // Add progress bar
        
        // 1. Get Helper Details (City, Location, WorkTypes)
        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(helperDoc -> {
                    HelperModel helper = helperDoc.toObject(HelperModel.class);
                    if (helper == null) {
                        // Add progress bar
                        return;
                    }

                    // 2. Fetch all Pending Bookings
                    db.collection("bookings")
                            .whereEqualTo("status", BookingStatus.PENDING.getValue())
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .get()
                            .addOnCompleteListener(task -> {
                                if (!isAdded() || !task.isSuccessful()) {
                                    // Add progress bar
                                    return;
                                }

                                SharedPreferences prefs = requireContext().getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
                                Set<String> rejectedIds = prefs.getStringSet("rejected_booking_ids", new HashSet<>());
                                
                                bookingList.clear();
                                List<BookingModel> allPending = new ArrayList<>();
                                for (QueryDocumentSnapshot doc : task.getResult()) {
                                    BookingModel booking = doc.toObject(BookingModel.class);
                                    if (!rejectedIds.contains(booking.getBookingId())) {
                                        allPending.add(booking);
                                    }
                                }

                                filterAndAddBookings(helper, allPending);
                            });
                });
    }

    private void filterAndAddBookings(HelperModel helper, List<BookingModel> pendingBookings) {
        if (pendingBookings.isEmpty()) {
            // Add progress bar
            updateUI();
            return;
        }

        final int[] processedCount = {0};
        
        for (BookingModel booking : pendingBookings) {
            // Check if Service matches Helper's WorkTypes
            db.collection("services").document(booking.getServiceId()).get()
                    .addOnSuccessListener(serviceDoc -> {
                        ServiceModel service = serviceDoc.toObject(ServiceModel.class);
                        List<String> helperSkills = helper.getJobDetails().getWorkType();

                        Log.d("DEBUG", "Service matched for booking: " + booking.getBookingId());
                        
                        if (service != null && helperSkills != null && helperSkills.contains(service.getName())) {
                            
                            // Check Customer Location and City
                            db.collection("customers").document(booking.getCustomerId()).get()
                                    .addOnSuccessListener(customerDoc -> {
                                        CustomerModel customer = customerDoc.toObject(CustomerModel.class);
                                        if (customer != null && customer.getAddress() != null && helper.getAddress() != null) {
                                            
                                            // City Filter
                                            if (customer.getAddress().getCity().equalsIgnoreCase(helper.getAddress().getCity())) {
                                                
                                                // Distance Filter (10 km)
                                                float[] results = new float[1];
                                                GeoPoint hLoc = helper.getLocation();
                                                GeoPoint cLoc = customer.getLocation();
                                                
                                                if (hLoc != null && cLoc != null) {
                                                    Location.distanceBetween(
                                                            hLoc.getLatitude(), hLoc.getLongitude(),
                                                            cLoc.getLatitude(), cLoc.getLongitude(),
                                                            results
                                                    );

                                                    if (results[0] <= 10000) {
                                                        bookingList.add(booking);
                                                        Log.d("DEBUG", "Distance: " + results[0]);
                                                    }
                                                }
                                            }
                                        }
                                        checkCompletion(processedCount, pendingBookings.size());
                                    });
                        } else {
                            checkCompletion(processedCount, pendingBookings.size());
                        }
                    });
        }
        Log.d("DEBUG", "Total Pending: " + pendingBookings.size());
    }

    private void checkCompletion(int[] count, int total) {
        count[0]++;
        if (count[0] == total) {
            // Add progress bar
            updateUI();
        }
    }

    private void updateUI() {
        adapter.notifyDataSetChanged();
        if (bookingList.isEmpty()) {
            binding.noBookingText.setVisibility(View.VISIBLE);
            binding.infoBanner.setVisibility(View.GONE);
        } else {
            binding.noBookingText.setVisibility(View.GONE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
