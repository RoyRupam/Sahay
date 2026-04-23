package com.example.sahay.helper;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.adapters.PendingRequestAdapter;
import com.example.sahay.adapters.TodayScheduleAdapter;
import com.example.sahay.databinding.FragmentHelperHomeBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.profile_settings.NotificationActivity;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class HelperHomeFragment extends Fragment {

    private FragmentHelperHomeBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private List<BookingModel> pendingBookingsList;
    private PendingRequestAdapter pendingRequestAdapter;
    private List<BookingModel> todayScheduleList;
    private TodayScheduleAdapter todayScheduleAdapter;
    private LoadingDialog loader;
    private int tasksToComplete = 5;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentHelperHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(requireContext());

        binding.notificationBell.setOnClickListener(v -> {
            startActivity(new Intent(requireContext(), NotificationActivity.class));
        });

        binding.viewAllPendingText.setOnClickListener(v -> {
            if (getActivity() instanceof HelperDashboardActivity) {
                ((HelperDashboardActivity) getActivity()).switchToBookingFragment();
            }
        });

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        setupRecyclerViews();
        loader.show();
        fetchHelperData();
        fetchAvailableRequests();
        fetchTodayJobStats();
        fetchWeeklyEarnings();
        fetchTodaySchedule();
    }

    private void checkAndDismissLoader() {
        tasksToComplete--;
        if (tasksToComplete <= 0 && loader != null) {
            loader.dismiss();
        }
    }

    private void setupRecyclerViews() {
        // Pending Requests
        pendingBookingsList = new ArrayList<>();
        pendingRequestAdapter = new PendingRequestAdapter(pendingBookingsList);
        binding.pendingRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.pendingRequestsRecyclerView.setAdapter(pendingRequestAdapter);

        // Today's Schedule
        todayScheduleList = new ArrayList<>();
        todayScheduleAdapter = new TodayScheduleAdapter(todayScheduleList);
        binding.todayScheduleRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.todayScheduleRecyclerView.setAdapter(todayScheduleAdapter);
    }

    private void fetchHelperData() {
        if (mAuth.getCurrentUser() == null) {
            checkAndDismissLoader();
            return;
        }
        String helperId = mAuth.getCurrentUser().getUid();

        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    HelperModel helper = documentSnapshot.toObject(HelperModel.class);
                    if (helper != null) {
                        binding.helperName.setText(helper.getName());
                        Glide.with(this)
                                .load(helper.getProfileImage())
                                .placeholder(R.drawable.profile_placeholder)
                                .into(binding.profileImage);

                        binding.onlineSwitch.setChecked(helper.isAvailability());
                        updateOnlineStatusText(helper.isAvailability());

                        binding.onlineSwitch.setOnCheckedChangeListener((buttonView,
                                                                         isChecked) -> {
                            updateAvailabilityStatus(helperId, isChecked);
                        });
                    }
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void updateAvailabilityStatus(String helperId, boolean isAvailable) {
        db.collection("helpers").document(helperId)
                .update("availability", isAvailable)
                .addOnSuccessListener(aVoid -> {
                    if (binding == null) return;
                    updateOnlineStatusText(isAvailable);
                    Toast.makeText(getContext(), isAvailable ? "You are now Online" : "You are now Offline",
                            Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    if (binding == null) return;
                    binding.onlineSwitch.setChecked(!isAvailable);
                    Toast.makeText(getContext(), "Failed to update status", Toast.LENGTH_SHORT).show();
                });
    }

    private void updateOnlineStatusText(boolean isOnline) {
        binding.youAreOnlineText.setText(isOnline ? "You are Online" : "You are Offline");
    }

    private void fetchTodayJobStats() {
        if (mAuth.getCurrentUser() == null) {
            checkAndDismissLoader();
            return;
        }
        String helperId = mAuth.getCurrentUser().getUid();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startOfDay = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endOfDay = cal.getTime();

        db.collection("bookings")
                .whereEqualTo("helperId", helperId)
                .whereGreaterThanOrEqualTo("startTime", new Timestamp(startOfDay))
                .whereLessThanOrEqualTo("startTime", new Timestamp(endOfDay))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    int totalJobs = queryDocumentSnapshots.size();
                    int completedJobs = 0;
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String status = doc.getString("status");
                        if (BookingStatus.COMPLETED.getValue().equals(status)) {
                            completedJobs++;
                        }
                    }
                    binding.jobsTodayCount.setText(completedJobs + " / " + totalJobs);
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void fetchWeeklyEarnings() {
        if (mAuth.getCurrentUser() == null) {
            checkAndDismissLoader();
            return;
        }
        String helperId = mAuth.getCurrentUser().getUid();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.DAY_OF_WEEK, cal.getFirstDayOfWeek());
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startOfWeek = cal.getTime();

        db.collection("bookings")
                .whereEqualTo("helperId", helperId)
                .whereEqualTo("status", BookingStatus.COMPLETED.getValue())
                .whereGreaterThanOrEqualTo("startTime", new Timestamp(startOfWeek))
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    double totalEarnings = 0;
                    int platformFee = 15;
                    
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        BookingModel booking = doc.toObject(BookingModel.class);
                        totalEarnings += (booking.getTotalAmount() - platformFee);
                    }
                    
                    binding.weeklyEarningsAmount.setText(String.format(Locale.getDefault(),
                            "₹%.0f", totalEarnings));
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void fetchTodaySchedule() {
        if (mAuth.getCurrentUser() == null) {
            checkAndDismissLoader();
            return;
        }
        String helperId = mAuth.getCurrentUser().getUid();

        Calendar cal = Calendar.getInstance();
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        Date startOfDay = cal.getTime();

        cal.set(Calendar.HOUR_OF_DAY, 23);
        cal.set(Calendar.MINUTE, 59);
        cal.set(Calendar.SECOND, 59);
        Date endOfDay = cal.getTime();

        db.collection("bookings")
                .whereEqualTo("helperId", helperId)
                .whereIn("status", Arrays.asList(BookingStatus.ACTIVE.getValue(),
                        BookingStatus.CONFIRMED.getValue()))
                .whereGreaterThanOrEqualTo("startTime", new Timestamp(startOfDay))
                .whereLessThanOrEqualTo("startTime", new Timestamp(endOfDay))
                .orderBy("startTime", Query.Direction.ASCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        checkAndDismissLoader();
                        return;
                    }
                    todayScheduleList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        todayScheduleList.add(doc.toObject(BookingModel.class));
                    }
                    todayScheduleAdapter.notifyDataSetChanged();
                    
                    if (todayScheduleList.isEmpty()) {
                        binding.todayScheduleRecyclerView.setVisibility(View.GONE);
                        binding.noScheduleText.setVisibility(View.VISIBLE);
                    } else {
                        binding.todayScheduleRecyclerView.setVisibility(View.VISIBLE);
                        binding.noScheduleText.setVisibility(View.GONE);
                    }
                    checkAndDismissLoader();
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void fetchAvailableRequests() {
        if (mAuth.getCurrentUser() == null) {
            checkAndDismissLoader();
            return;
        }
        String helperId = mAuth.getCurrentUser().getUid();

        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(helperDoc -> {
                    HelperModel helper = helperDoc.toObject(HelperModel.class);
                    if (helper == null) {
                        checkAndDismissLoader();
                        return;
                    }

                    db.collection("bookings")
                            .whereEqualTo("status", BookingStatus.PENDING.getValue())
                            .orderBy("createdAt", Query.Direction.DESCENDING)
                            .get()
                            .addOnCompleteListener(task -> {
                                if (isAdded() && task.isSuccessful()) {
                                    SharedPreferences prefs = requireContext().getSharedPreferences("SahayPrefs",
                                            Context.MODE_PRIVATE);
                                    Set<String> rejectedIds = prefs.getStringSet("rejected_booking_ids",
                                            new HashSet<>());
                                    List<BookingModel> allPending = new ArrayList<>();
                                    for (QueryDocumentSnapshot doc : task.getResult()) {
                                        BookingModel booking = doc.toObject(BookingModel.class);
                                        if (!rejectedIds.contains(booking.getBookingId())) {
                                            allPending.add(booking);
                                        }
                                    }
                                    allPending.removeIf(bookingModel -> bookingModel.getHelperId() != null &&
                                            !bookingModel.getHelperId().equals(helperId));
                                    filterBookings(helper, allPending);
                                } else {
                                    checkAndDismissLoader();
                                }
                            });
                })
                .addOnFailureListener(e -> checkAndDismissLoader());
    }

    private void filterBookings(HelperModel helper, List<BookingModel> pendingBookings) {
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
        pendingBookingsList.clear();

        for (BookingModel booking : pendingBookings) {
            db.collection("services").document(booking.getServiceId()).get()
                    .addOnSuccessListener(serviceDoc -> {
                        ServiceModel service = serviceDoc.toObject(ServiceModel.class);

                        if (service != null && helperSkills.contains(service.getName())) {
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
                                                    pendingBookingsList.add(booking);
                                                }
                                            }
                                        }
                                        checkCompletion(processedCount, pendingBookings.size());
                                    })
                                    .addOnFailureListener(e ->
                                            checkCompletion(processedCount, pendingBookings.size()));
                        } else {
                            checkCompletion(processedCount, pendingBookings.size());
                        }
                    })
                    .addOnFailureListener(e ->
                        checkCompletion(processedCount, pendingBookings.size()));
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
            pendingRequestAdapter.notifyDataSetChanged();
            if (pendingBookingsList.isEmpty()) {
                binding.pendingRequestsRecyclerView.setVisibility(View.GONE);
                binding.noPendingText.setVisibility(View.VISIBLE);
            } else {
                binding.pendingRequestsRecyclerView.setVisibility(View.VISIBLE);
                binding.noPendingText.setVisibility(View.GONE);
            }
        }
        checkAndDismissLoader();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
