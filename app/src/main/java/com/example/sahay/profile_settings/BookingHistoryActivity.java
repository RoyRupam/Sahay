package com.example.sahay.profile_settings;

import android.os.Bundle;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingHistoryActivity extends AppCompatActivity {

    private ActivityBookingHistoryBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userRole;
    private List<CompletedBooking> completedBookingsList = new ArrayList<>();
    private CompletedBookingAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityBookingHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        setupRecyclerView();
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
        adapter = new CompletedBookingAdapter(completedBookingsList);
        binding.completedBookingsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.completedBookingsRecyclerView.setAdapter(adapter);
    }

    private void fetchUserRoleAndBookings() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        if ("customer".equals(userRole)) {
                            binding.statsTitle.setText("TOTAL SPENDING");
                        } else if ("helper".equals(userRole)) {
                            binding.statsTitle.setText("TOTAL EARNINGS");
                        }
                        fetchCompletedBookings(uid);
                    }
                });
    }

    private void fetchCompletedBookings(String uid) {
        String idField = "customer".equals(userRole) ? "customerId" : "helperId";

        db.collection("bookings")
                .whereEqualTo(idField, uid)
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    completedBookingsList.clear();
                    double totalAmount = 0;
                    int platformFee = 15;

                    if (queryDocumentSnapshots.isEmpty()) {
                        binding.totalAmountValue.setText("₹0");
                        adapter.notifyDataSetChanged();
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
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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
                                                    booking.getCreatedAt(),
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
}
