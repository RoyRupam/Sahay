package com.example.sahay.booking;

import android.content.Context;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Bundle;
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
import com.example.sahay.utils.LoadingDialog;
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
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentBookingBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(requireContext());
        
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
        binding.tabUpcoming.setOnClickListener(v -> selectTab(binding.tabUpcoming, BookingStatus.CONFIRMED.getValue(), "ACTIVE & UPCOMING BOOKINGS"));
        binding.tabCompleted.setOnClickListener(v -> selectTab(binding.tabCompleted, BookingStatus.COMPLETED.getValue(), "COMPLETED BOOKINGS"));
    }

    private void selectTab(TextView selected, String status, String label) {
        if (selected.isSelected()) return;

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

        loader.show();
        String uid = mAuth.getCurrentUser().getUid();

        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        adapter.setUserRole(userRole);
                        fetchBookings();
                    } else {
                        loader.dismiss();
                        Toast.makeText(getContext(), "User profile not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(getContext(), "Error fetching role: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void fetchBookings() {
        if (mAuth.getCurrentUser() == null || userRole == null) return;

        loader.show();
        String userId = mAuth.getCurrentUser().getUid();

        if (userRole.equals("helper") && currentFilterStatus.equals(BookingStatus.PENDING.getValue())) {
            fetchAvailableRequestsForHelper(userId);
        } else {
            fetchStandardBookings(userId);
        }
    }

    private void fetchStandardBookings(String userId) {
        String idField = userRole.equals("helper") ? "helperId" : "customerId";
        bookingList.clear();

        if(currentFilterStatus.equals(BookingStatus.CONFIRMED.getValue())) {
            final int[] queriesDone = {0};
            // Query for ACTIVE status
            db.collection("bookings")
                    .whereEqualTo(idField, userId)
                    .whereEqualTo("status", BookingStatus.ACTIVE.getValue())
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (isAdded() && task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                bookingList.add(document.toObject(BookingModel.class));
                            }
                        }
                        queriesDone[0]++;
                        if (queriesDone[0] == 2) updateUI();
                    });

            // Query for CONFIRMED status
            db.collection("bookings")
                    .whereEqualTo(idField, userId)
                    .whereEqualTo("status", currentFilterStatus)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (isAdded() && task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                bookingList.add(document.toObject(BookingModel.class));
                            }
                        }
                        queriesDone[0]++;
                        if (queriesDone[0] == 2) updateUI();
                    });
        } else {
            db.collection("bookings")
                    .whereEqualTo(idField, userId)
                    .whereEqualTo("status", currentFilterStatus)
                    .orderBy("createdAt", Query.Direction.DESCENDING)
                    .get()
                    .addOnCompleteListener(task -> {
                        if (isAdded() && task.isSuccessful()) {
                            for (QueryDocumentSnapshot document : task.getResult()) {
                                bookingList.add(document.toObject(BookingModel.class));
                            }
                        }
                        updateUI();
                    });
        }
    }

    private void fetchAvailableRequestsForHelper(String helperId) {
        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(helperDoc -> {
                    HelperModel helper = helperDoc.toObject(HelperModel.class);
                    if (helper == null) {
                        loader.dismiss();
                        return;
                    }
                    db.collection("bookings")
                            .whereEqualTo("status", BookingStatus.PENDING.getValue())
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .get()
                            .addOnCompleteListener(task -> {
                                if (!isAdded() || !task.isSuccessful()) {
                                    loader.dismiss();
                                    return;
                                }

                                SharedPreferences prefs = requireContext().getSharedPreferences("SahayPrefs",
                                        Context.MODE_PRIVATE);
                                Set<String> rejectedIds = prefs.getStringSet("rejected_booking_ids", new HashSet<>());

                                List<BookingModel> allPending = new ArrayList<>();
                                for (QueryDocumentSnapshot doc : task.getResult()) {
                                    BookingModel booking = doc.toObject(BookingModel.class);
                                    if (!rejectedIds.contains(booking.getBookingId())) {
                                        allPending.add(booking);
                                    }
                                }
                                allPending.removeIf(bookingModel -> bookingModel.getHelperId() != null &&
                                        !bookingModel.getHelperId().equals(helperId));
                                filterAndAddBookings(helper, allPending);
                            });
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void filterAndAddBookings(HelperModel helper, List<BookingModel> pendingBookings) {
        if (pendingBookings.isEmpty()) {
            updateUI();
            return;
        }

        List<String> helperSkills = helper.getJobDetails().getWorkType();
        String helperCity = helper.getAddress() != null ? helper.getAddress().getCity() : null;
        GeoPoint hLoc = helper.getLocation();

        if (helperCity == null || hLoc == null || helperSkills == null || helperSkills.isEmpty()) {
            updateUI();
            return;
        }

        final int[] processedCount = {0};
        bookingList.clear();
        
        for (BookingModel booking : pendingBookings) {
            // Check if Service matches Helper's WorkTypes
            db.collection("services").document(booking.getServiceId()).get()
                    .addOnSuccessListener(serviceDoc -> {
                        ServiceModel service = serviceDoc.toObject(ServiceModel.class);
                        
                        if (service != null && helperSkills.contains(service.getName())) {
                            
                            // Check Customer Location and City
                            db.collection("customers").document(booking.getCustomerId()).get()
                                    .addOnSuccessListener(customerDoc -> {
                                        CustomerModel customer = customerDoc.toObject(CustomerModel.class);
                                        if (customer != null && customer.getAddress() != null &&
                                                helperCity.equalsIgnoreCase(customer.getAddress().getCity())) {
                                            GeoPoint cLoc = customer.getLocation();
                                            if (cLoc != null) {
                                                float[] results = new float[1];
                                                Location.distanceBetween(hLoc.getLatitude(), hLoc.getLongitude(),
                                                        cLoc.getLatitude(), cLoc.getLongitude(), results);
                                                if (results[0] <= 10000) {
                                                    bookingList.add(booking);
                                                }
                                            }
                                        }
                                        checkCompletion(processedCount, pendingBookings.size());
                                    })
                                    .addOnFailureListener(e -> checkCompletion(processedCount, pendingBookings.size()));
                        } else {
                            checkCompletion(processedCount, pendingBookings.size());
                        }
                    })
                    .addOnFailureListener(e -> checkCompletion(processedCount, pendingBookings.size()));
        }
    }

    private void checkCompletion(int[] count, int total) {
        count[0]++;
        if (count[0] == total) {
            updateUI();
        }
    }

    private void updateUI() {
        if (isAdded()) {
            adapter.notifyDataSetChanged();
            if (bookingList.isEmpty()) {
                binding.noBookingText.setVisibility(View.VISIBLE);
                binding.infoBanner.setVisibility(View.GONE);
            } else {
                binding.noBookingText.setVisibility(View.GONE);
            }
        }
        loader.dismiss();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
