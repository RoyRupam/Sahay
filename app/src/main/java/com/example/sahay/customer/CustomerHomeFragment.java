package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.adapters.HelperAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentCustomerHomeBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.models.UserAddress;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class CustomerHomeFragment extends Fragment {

    private FragmentCustomerHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;
    private HelperAdapter helperAdapter;
    private List<HelperModel> helpersList;
    private LoadingDialog loader;
    private int tasksToComplete = 4;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(requireContext());

        // Services setup
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList, false, service -> {
            Intent intent = new Intent(requireContext(), ChooseServiceActivity.class);
            intent.putExtra("serviceId", service.getServiceId());
            startActivity(intent);
        });
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        // Helpers setup
        helpersList = new ArrayList<>();
        helperAdapter = new HelperAdapter(helpersList);
        binding.helpersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.helpersRecyclerView.setAdapter(helperAdapter);

        loader.show();
        fetchServicesFromFirestore();
        fetchHelpersFromFirestore();
        fetchUserNameAndLocation();
        fetchUpcomingBooking();

        binding.notificationBell.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), NotificationActivity.class));
        });

        binding.searchBar.setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), ChooseServiceActivity.class);
            intent.putExtra("isSearch", true);
            startActivity(intent);
        });
        
        binding.bookNowButton.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ChooseServiceActivity.class));
        });
        
        binding.seeAllServicesText.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), ChooseServiceActivity.class));
        });

        binding.arrowRightButton.setOnClickListener(v -> {
            LinearLayoutManager layoutManager = (LinearLayoutManager) binding.helpersRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                int lastVisible = layoutManager.findLastVisibleItemPosition();
                if (lastVisible < helperAdapter.getItemCount() - 1) {
                    binding.helpersRecyclerView.smoothScrollToPosition(lastVisible + 1);
                }
            }
        });

        binding.arrowLeftButton.setOnClickListener(v -> {
            LinearLayoutManager layoutManager = (LinearLayoutManager) binding.helpersRecyclerView.getLayoutManager();
            if (layoutManager != null) {
                int firstVisible = layoutManager.findFirstVisibleItemPosition();
                if (firstVisible > 0) {
                    binding.helpersRecyclerView.smoothScrollToPosition(firstVisible - 1);
                }
            }
        });

        return binding.getRoot();
    }

    private void checkAndDismissLoader() {
        tasksToComplete--;
        if (tasksToComplete <= 0 && loader != null) {
            loader.dismiss();
        }
    }
    
    private void fetchUserNameAndLocation() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            db.collection("customers").document(currentUser.getUid()).get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (binding == null) {
                            checkAndDismissLoader();
                            return;
                        }
                        if (documentSnapshot.exists()) {
                            CustomerModel customer = documentSnapshot.toObject(CustomerModel.class);
                            if (customer != null) {
                                String name = customer.getName();
                                if (name != null && !name.isEmpty()) {
                                    String greeting = getGreeting();
                                    binding.greetingText.setText(greeting + ", " + name);
                                }

                                UserAddress address = customer.getAddress();
                                if (address != null) {
                                    binding.locationText.setText(address.getAddressLine());
                                    binding.locationText.setSingleLine(true);
                                    binding.locationText.setEllipsize(android.text.TextUtils.TruncateAt.END);
                                }
                            }
                        }
                        checkAndDismissLoader();
                    })
                    .addOnFailureListener(e -> checkAndDismissLoader());
        } else {
            checkAndDismissLoader();
        }
    }

    private void fetchUpcomingBooking() {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser == null) {
            checkAndDismissLoader();
            return;
        }

        db.collection("bookings")
                .whereEqualTo("customerId", currentUser.getUid())
                .whereIn("status", Arrays.asList(BookingStatus.PENDING.getValue(), BookingStatus.CONFIRMED.getValue()))
                .whereGreaterThanOrEqualTo("startTime", Timestamp.now())
                .orderBy("startTime", Query.Direction.ASCENDING)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    if (!queryDocumentSnapshots.isEmpty()) {
                        BookingModel booking = queryDocumentSnapshots.getDocuments().get(0).toObject(BookingModel.class);
                        if (booking != null) {
                            binding.upcomingBookingText.setVisibility(View.VISIBLE);
                            binding.upcomingBookingCard.setVisibility(View.VISIBLE);
                            
                            // Set Time
                            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, hh:mm a", Locale.getDefault());
                            String timeStr = sdf.format(booking.getStartTime().toDate());
                            binding.bookingTime.setText(timeStr);
                            
                            // Set Status Text
                            String status = booking.getStatus();
                            binding.confirmedText.setText(status.toUpperCase());
                            
                            // Fetch Service Name
                            db.collection("services").document(booking.getServiceId()).get()
                                    .addOnSuccessListener(doc -> {
                                        if (binding == null) return;
                                        if (doc.exists()) {
                                            binding.bookingTitle.setText(doc.getString("name"));
                                        }
                                    });
                        }
                    } else {
                        binding.upcomingBookingText.setVisibility(View.GONE);
                        binding.upcomingBookingCard.setVisibility(View.GONE);
                    }
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> {
                    if (binding != null) {
                        binding.upcomingBookingText.setVisibility(View.GONE);
                        binding.upcomingBookingCard.setVisibility(View.GONE);
                    }
                    checkAndDismissLoader();
                });
    }

    private String getGreeting() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);

        if (hour >= 0 && hour < 12) {
            return "Good Morning";
        } else if (hour >= 12 && hour < 16) {
            return "Good Afternoon";
        } else if (hour >= 16 && hour < 20) {
            return "Good Evening";
        } else {
            return "Good Night";
        }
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
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Error getting services: " +
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    checkAndDismissLoader();
                });
    }

    private void fetchHelpersFromFirestore() {
        db.collection("helpers")
                .whereEqualTo("status", UserStatus.APPROVED.getValue())
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    if (task.isSuccessful()) {
                        helpersList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            HelperModel helper = document.toObject(HelperModel.class);
                            helpersList.add(helper);
                        }
                        // Sort by averageRating descending
                        helpersList.sort((h1, h2) -> {
                            double r1 = (h1.getJobDetails() != null) ? h1.getJobDetails().getRatingAverage() : 0.0;
                            double r2 = (h2.getJobDetails() != null) ? h2.getJobDetails().getRatingAverage() : 0.0;
                            return Double.compare(r2, r1);
                        });
                        helperAdapter.notifyDataSetChanged();
                    } else {
                        if (getContext() != null) {
                            Toast.makeText(getContext(), "Error getting helpers: " +
                                    task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    }
                    checkAndDismissLoader();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
