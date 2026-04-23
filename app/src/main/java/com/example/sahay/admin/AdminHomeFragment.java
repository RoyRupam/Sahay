package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.sahay.adapters.QueueAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentAdminHomeBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.profile_settings.ManageServicesActivity;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AdminHomeFragment extends Fragment implements QueueAdapter.OnQueueActionListener {

    private FragmentAdminHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;
    
    private QueueAdapter queueAdapter;
    private List<HelperModel> pendingHelpersList;
    private LoadingDialog loader;
    private int tasksToComplete = 4;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(requireContext());
        
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList, false, service -> {
            // Handle service click
        });
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        pendingHelpersList = new ArrayList<>();
        queueAdapter = new QueueAdapter(pendingHelpersList, this);
        binding.verificationQueueRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.verificationQueueRecyclerView.setAdapter(queueAdapter);

        binding.viewAllServicesText.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ManageServicesActivity.class));
        });
        
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        loader.show();
        fetchBookingStats();
        fetchUserDistribution();
        fetchPendingHelpers();
        fetchServicesFromFirestore();
    }

    private void checkAndDismissLoader() {
        tasksToComplete--;
        if (tasksToComplete <= 0 && loader != null) {
            loader.dismiss();
        }
    }

    private void fetchBookingStats() {
        db.collection("bookings")
                .whereIn("status", Arrays.asList(BookingStatus.CONFIRMED.getValue(), BookingStatus.ACTIVE.getValue()))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding != null) {
                        binding.activeBookingsCount.setText(String.valueOf(queryDocumentSnapshots.size()));
                    }
                });

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
        Date startOfToday = cal.getTime();
        db.collection("bookings")
                .whereGreaterThanOrEqualTo("createdAt", new Timestamp(startOfToday))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    double totalRevenue = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        totalRevenue += booking.getTotalAmount();
                    }
                    NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("en", "IN"));
                    String formattedRevenue = formatter.format(totalRevenue).replace(".00", "");
                    binding.todayRevenueText.setText(formattedRevenue);
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void fetchUserDistribution() {
        db.collection("customers").get().addOnSuccessListener(customerSnapshots -> {
            int customerCount = customerSnapshots.size();
            
            db.collection("helpers").get().addOnSuccessListener(helperSnapshots -> {
                if (binding == null) {
                    checkAndDismissLoader();
                    return;
                }
                int helperCount = helperSnapshots.size();
                int totalUsers = customerCount + helperCount;

                binding.totalUsersTag.setText("Total: " + totalUsers);

                if (totalUsers > 0) {
                    int customerPercent = (customerCount * 100) / totalUsers;
                    int helperPercent = (helperCount * 100) / totalUsers;

                    binding.customersValue.setText(customerCount + " (" + customerPercent + "%)");
                    binding.customersProgress.setProgress(customerPercent);

                    binding.maidsValue.setText(helperCount + " (" + helperPercent + "%)");
                    binding.maidsProgress.setProgress(helperPercent);
                } else {
                    binding.customersValue.setText("0 (0%)");
                    binding.customersProgress.setProgress(0);
                    binding.maidsValue.setText("0 (0%)");
                    binding.maidsProgress.setProgress(0);
                }
                checkAndDismissLoader();
            })
            .addOnFailureListener(e -> checkAndDismissLoader());
        })
        .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void fetchPendingHelpers() {
        db.collection("helpers")
                .whereEqualTo("status", UserStatus.PENDING.getValue())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    if (task.isSuccessful()) {
                        pendingHelpersList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            HelperModel helper = document.toObject(HelperModel.class);
                            pendingHelpersList.add(helper);
                        }
                        
                        // Handle layout visibility based on queue emptiness
                        if (pendingHelpersList.isEmpty()) {
                            binding.verificationQueueContainer.setVisibility(View.GONE);
                        } else {
                            binding.verificationQueueContainer.setVisibility(View.VISIBLE);
                        }
                        
                        queueAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error getting helpers: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    checkAndDismissLoader();
                });
    }

    private void fetchServicesFromFirestore() {
        db.collection("services")
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    if (task.isSuccessful()) {
                        servicesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            ServiceModel service = document.toObject(ServiceModel.class);
                            servicesList.add(service);
                            if(servicesList.size() >= 6) break;
                        }
                        serviceAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error getting services: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                    checkAndDismissLoader();
                });
    }

    @Override
    public void onAccept(HelperModel helper) {
        updateHelperStatus(helper, UserStatus.APPROVED.getValue());
    }

    @Override
    public void onDecline(HelperModel helper) {
        updateHelperStatus(helper, UserStatus.REJECTED.getValue());
    }

    private void updateHelperStatus(HelperModel helper, String newStatus) {
        loader.show();
        db.collection("helpers").document(helper.getHelperId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    loader.dismiss();
                    Toast.makeText(getContext(), "Helper " + newStatus, Toast.LENGTH_SHORT).show();
                    fetchPendingHelpers(); // Refresh the list and its visibility
                    fetchUserDistribution(); // Refresh distribution
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(getContext(), "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
