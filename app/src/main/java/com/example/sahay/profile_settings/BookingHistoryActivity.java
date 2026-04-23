package com.example.sahay.profile_settings;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.CompletedBookingAdapter;
import com.example.sahay.databinding.ActivityBookingHistoryBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CompletedBooking;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.android.material.chip.Chip;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingHistoryActivity extends AppCompatActivity {

    private ActivityBookingHistoryBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userRole;
    private List<CompletedBooking> allBookingsList = new ArrayList<>();
    private List<CompletedBooking> filteredList = new ArrayList<>();
    private CompletedBookingAdapter adapter;
    private LoadingDialog loader;
    
    private String currentTimeFilter = "all"; // all, today, week, month
    private boolean searchByService = false;
    private String currentSearchQuery = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityBookingHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupRecyclerView();
        setupChips();
        setupSearch();
        fetchUserRoleAndBookings();

        binding.backArrow.setOnClickListener(v -> finish());
        
        binding.filterButton.setOnClickListener(v -> {
            if (binding.filterOptionsScrollView.getVisibility() == View.VISIBLE) {
                binding.filterOptionsScrollView.setVisibility(View.GONE);
            } else {
                binding.filterOptionsScrollView.setVisibility(View.VISIBLE);
            }
        });
    }

    private void setupRecyclerView() {
        adapter = new CompletedBookingAdapter(filteredList);
        binding.completedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.completedBookingsRecyclerView.setAdapter(adapter);
    }

    private void setupChips() {
        binding.chipAllTime.setOnClickListener(v -> {
            currentTimeFilter = "all";
            searchByService = false;
            updateSearchHint();
            applyFilters();
        });
        binding.chipToday.setOnClickListener(v -> {
            currentTimeFilter = "today";
            searchByService = false;
            updateSearchHint();
            applyFilters();
        });
        binding.chipThisWeek.setOnClickListener(v -> {
            currentTimeFilter = "week";
            searchByService = false;
            updateSearchHint();
            applyFilters();
        });
        binding.chipThisMonth.setOnClickListener(v -> {
            currentTimeFilter = "month";
            searchByService = false;
            updateSearchHint();
            applyFilters();
        });
        binding.chipServiceName.setOnClickListener(v -> {
            searchByService = true;
            updateSearchHint();
            applyFilters();
        });

        handleChipSelectionColor(binding.chipAllTime.getId());
    }

    private void updateSearchHint() {
        if (searchByService) {
            binding.searchBar.setHint("Search by service name...");
        } else {
            if ("customer".equals(userRole)) {
                binding.searchBar.setHint("Search by helper name...");
            } else {
                binding.searchBar.setHint("Search by customer name...");
            }
        }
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

    private void fetchUserRoleAndBookings() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        loader.show();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        if ("customer".equals(userRole)) {
                            binding.statsTitle.setText("TOTAL SPENDING");
                        } else if ("helper".equals(userRole)) {
                            binding.statsTitle.setText("TOTAL EARNINGS");
                        }
                        updateSearchHint();
                        fetchCompletedBookings(uid);
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void fetchCompletedBookings(String uid) {
        String idField = "customer".equals(userRole) ? "customerId" : "helperId";

        db.collection("bookings")
                .whereEqualTo(idField, uid)
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .orderBy("endTime", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    allBookingsList.clear();
                    double totalAmount = 0;
                    int platformFee = 15;
                    if (queryDocumentSnapshots.isEmpty()) {
                        binding.totalAmountValue.setText("₹0");
                        loader.dismiss();
                        applyFilters();
                        return;
                    }
                    final int total = queryDocumentSnapshots.size();
                    final int[] processed = {0};
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        if ("customer".equals(userRole)) {
                            totalAmount += booking.getTotalAmount();
                        } else {
                            totalAmount += (booking.getTotalAmount() - platformFee);
                        }
                        fetchFullDetails(booking, total, processed);
                    }
                    binding.totalAmountValue.setText(String.format(Locale.getDefault(), "₹%.0f", totalAmount));
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                    if ("customer".equals(userRole)) {
                        // Customer searching for helper name
                        String helper = booking.getHelperName() != null ? booking.getHelperName().toLowerCase() : "";
                        matchesSearch = helper.contains(currentSearchQuery);
                    } else {
                        // Helper searching for customer name
                        String customer = booking.getCustomerName() != null ? booking.getCustomerName().toLowerCase() : "";
                        matchesSearch = customer.contains(currentSearchQuery);
                    }
                }
            }

            if (matchesTime && matchesSearch) {
                filteredList.add(booking);
            }
        }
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
            Chip chip = findViewById(id);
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
}
