package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.auth.LoginActivity;
import com.example.sahay.databinding.FragmentAdminSettingBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.FeedbackModel;
import com.example.sahay.profile_settings.AboutUsActivity;
import com.example.sahay.profile_settings.ManageServicesActivity;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.profile_settings.ReviewFeedbackActivity;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.Locale;

public class AdminSettingFragment extends Fragment {
    FragmentAdminSettingBinding binding;
    FirebaseFirestore db;
    private LoadingDialog loader;
    private int tasksToComplete = 3;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminSettingBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(requireContext());

        binding.manageServiceLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ManageServicesActivity.class));
        });

        binding.notificationsLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), NotificationActivity.class));
        });

        binding.reviewFeedbackLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ReviewFeedbackActivity.class));
        });

        binding.aboutUsLayout.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), AboutUsActivity.class));
        });

        binding.logoutContainer.setOnClickListener(v -> {
            FirebaseAuth.getInstance().signOut();
            startActivity(new Intent(getContext(), LoginActivity.class));
            if (getActivity() != null) {
                getActivity().finishAffinity();
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        loader.show();
        fetchStats();
    }

    private void checkAndDismissLoader() {
        tasksToComplete--;
        if (tasksToComplete <= 0 && loader != null) {
            loader.dismiss();
        }
    }

    private void fetchStats() {
        // 1. Fetch Total Users
        db.collection("customers").get()
                .addOnSuccessListener(queryDocumentSnapshots1 -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    db.collection("helpers").get()
                            .addOnSuccessListener(queryDocumentSnapshots2 -> {
                                if (binding != null) {
                                    binding.totalUsersValue.setText(String.valueOf(queryDocumentSnapshots1.size() +
                                            queryDocumentSnapshots2.size()));
                                }
                                checkAndDismissLoader();
                            })
                            .addOnFailureListener(e -> checkAndDismissLoader());
                })
                .addOnFailureListener(e -> {
                    checkAndDismissLoader();
                });

        // 2. Fetch Completed Bookings and Total Earnings
        db.collection("bookings")
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    
                    int completedCount = queryDocumentSnapshots.size();
                    double totalEarnings = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        totalEarnings += booking.getTotalAmount();
                    }
                    binding.completedBookingsValue.setText(String.valueOf(completedCount));
                    binding.totalEarningsValue.setText(String.format(Locale.getDefault(),
                            "₹%.0f", totalEarnings));
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());

        // 3. Fetch Average Rating from feedbacks
        db.collection("feedbacks").get().addOnSuccessListener(
                queryDocumentSnapshots -> {
            if (binding == null) {
                checkAndDismissLoader();
                return;
            }
            
            if (queryDocumentSnapshots.isEmpty()) {
                binding.averageRatingValue.setText("0.0");
                checkAndDismissLoader();
                return;
            }
            double sumRatings = 0;
            int count = queryDocumentSnapshots.size();
            for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                FeedbackModel feedback = doc.toObject(FeedbackModel.class);
                sumRatings += feedback.getRating();
            }
            double average = sumRatings / count;
            binding.averageRatingValue.setText(String.format(Locale.getDefault(), "%.1f", average));
            checkAndDismissLoader();
        })
        .addOnFailureListener(e -> checkAndDismissLoader());
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
