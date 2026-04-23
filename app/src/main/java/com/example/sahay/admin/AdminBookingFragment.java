package com.example.sahay.admin;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.sahay.utils.LoadingDialog;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AdminBookingFragment extends Fragment {

    private FragmentAdminBookingBinding binding;
    private FirebaseFirestore db;
    private List<CompletedBooking> allBookingsList = new ArrayList<>();
    private List<CompletedBooking> filteredList = new ArrayList<>();
    private CompletedBookingAdapter adapter;
    private String currentTimeFilter = "all"; // all, today, week, month
    private boolean searchByService = false;
    private String currentSearchQuery = "";
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminBookingBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(requireContext());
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

        setupChips();
        setupSearch();
        setupRecyclerView();
        fetchCompletedBookings();
    }

    private void setupChips() {
        binding.chipAllTime.setOnClickListener(v -> {
            currentTimeFilter = "all";
            searchByService = false;
            binding.searchBar.setHint("Search by helper or customer...");
            applyFilters();
        });
        binding.chipToday.setOnClickListener(v -> {
            currentTimeFilter = "today";
            searchByService = false;
            binding.searchBar.setHint("Search by helper or customer...");
            applyFilters();
        });
        binding.chipThisWeek.setOnClickListener(v -> {
            currentTimeFilter = "week";
            searchByService = false;
            binding.searchBar.setHint("Search by helper or customer...");
            applyFilters();
        });
        binding.chipThisMonth.setOnClickListener(v -> {
            currentTimeFilter = "month";
            searchByService = false;
            binding.searchBar.setHint("Search by helper or customer...");
            applyFilters();
        });
        binding.chipServiceName.setOnClickListener(v -> {
            searchByService = true;
            binding.searchBar.setHint("Search by service name...");
            applyFilters();
        });

        // Initial color state
        handleChipSelectionColor(binding.chipAllTime.getId());
    }

    private void setupSearch() {
        binding.searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                currentSearchQuery = s.toString().toLowerCase().trim();
                applyFilters();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void setupRecyclerView() {
        adapter = new CompletedBookingAdapter(filteredList);
        binding.completedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.completedBookingsRecyclerView.setAdapter(adapter);
    }

    private void fetchCompletedBookings() {
        loader.show();
        db.collection("bookings")
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .orderBy("endTime", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        loader.dismiss();
                        return;
                    }
                    allBookingsList.clear();
                    
                    if (queryDocumentSnapshots.isEmpty()) {
                        loader.dismiss();
                        applyFilters();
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
                    loader.dismiss();
                    if (getContext() != null) {
                        Toast.makeText(getContext(), "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void fetchFullDetails(BookingModel booking, int total, int[] processed) {
        db.collection("services").document(booking.getServiceId()).get()
                .addOnSuccessListener(serviceDoc -> {
                    String serviceName = serviceDoc.getString("name");

                    db.collection("customers").document(booking.getCustomerId()).get()
                            .addOnSuccessListener(customerDoc -> {
                                String customerName = customerDoc.getString("name");
                                String customerImage = customerDoc.getString("profileImage");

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
                                                    booking.getEndTime(),
                                                    helperImage,
                                                    customerImage
                                            );

                                            allBookingsList.add(completed);
                                            checkProgress(total, processed);
                                        });
                            });
                });
    }

    private void checkProgress(int total, int[] processed) {
        processed[0]++;
        if (processed[0] == total) {
            allBookingsList.sort((a, b) ->
                    b.getCompletionDate().compareTo(a.getCompletionDate()));
            loader.dismiss();
            applyFilters();
        }
    }

    private void applyFilters() {
        // Handle Chip UI selection
        if (searchByService) {
            handleChipSelectionColor(binding.chipServiceName.getId());
        } else {
            if ("all".equals(currentTimeFilter)) handleChipSelectionColor(binding.chipAllTime.getId());
            else if ("today".equals(currentTimeFilter)) handleChipSelectionColor(binding.chipToday.getId());
            else if ("week".equals(currentTimeFilter)) handleChipSelectionColor(binding.chipThisWeek.getId());
            else if ("month".equals(currentTimeFilter)) handleChipSelectionColor(binding.chipThisMonth.getId());
        }

        filteredList.clear();

        Calendar now = Calendar.getInstance();
        int currentDay = now.get(Calendar.DAY_OF_YEAR);
        int currentYear = now.get(Calendar.YEAR);
        int currentWeek = now.get(Calendar.WEEK_OF_YEAR);
        int currentMonth = now.get(Calendar.MONTH);

        for (CompletedBooking booking : allBookingsList) {
            boolean matchesTime = true;
            if (booking.getCompletionDate() != null) {
                Calendar completionCal = Calendar.getInstance();
                completionCal.setTime(booking.getCompletionDate().toDate());
                
                if ("today".equals(currentTimeFilter)) {
                    matchesTime = completionCal.get(Calendar.YEAR) == currentYear &&
                                  completionCal.get(Calendar.DAY_OF_YEAR) == currentDay;
                } else if ("week".equals(currentTimeFilter)) {
                    matchesTime = completionCal.get(Calendar.YEAR) == currentYear &&
                                  completionCal.get(Calendar.WEEK_OF_YEAR) == currentWeek;
                } else if ("month".equals(currentTimeFilter)) {
                    matchesTime = completionCal.get(Calendar.YEAR) == currentYear &&
                                  completionCal.get(Calendar.MONTH) == currentMonth;
                }
            }

            boolean matchesSearch = true;
            if (!currentSearchQuery.isEmpty()) {
                if (searchByService) {
                    matchesSearch = booking.getServiceName().toLowerCase().contains(currentSearchQuery);
                } else {
                    String helper = booking.getHelperName() != null ? booking.getHelperName().toLowerCase() : "";
                    String customer = booking.getCustomerName() != null ? booking.getCustomerName().toLowerCase() : "";
                    matchesSearch = helper.contains(currentSearchQuery) || customer.contains(currentSearchQuery);
                }
            }

            if (matchesTime && matchesSearch) {
                filteredList.add(booking);
            }
        }

        binding.recentCompletionsTitle.setText("RECENT COMPLETIONS (" + filteredList.size() + ")");
        adapter.notifyDataSetChanged();
    }

    private void handleChipSelectionColor(int checkedId) {
        int[] chipIds = {
                binding.chipAllTime.getId(),
                binding.chipToday.getId(),
                binding.chipThisWeek.getId(),
                binding.chipThisMonth.getId(),
                binding.chipServiceName.getId()
        };

        for (int id : chipIds) {
            Chip chip = binding.getRoot().findViewById(id);
            if (chip == null) continue;

            if (id == checkedId) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#007AFF")));
                chip.setTextColor(Color.WHITE);
                chip.setChipStrokeWidth(0);
            } else {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.TRANSPARENT));
                chip.setTextColor(Color.BLACK);
                chip.setChipStrokeColor(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
                chip.setChipStrokeWidth(1f);
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
