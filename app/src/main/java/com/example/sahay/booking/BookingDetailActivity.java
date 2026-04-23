package com.example.sahay.booking;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityBookingDetailBinding;
import com.example.sahay.helper.HelperDashboardActivity;
import com.example.sahay.helper.OTPVerificationActivity;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.FeedbackModel;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.JobDetails;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.models.UserAddress;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class BookingDetailActivity extends AppCompatActivity {
    private static final int CALL_PERMISSION_REQUEST_CODE = 101;
    private ActivityBookingDetailBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String bookingId;
    private String userRole = "";
    private BookingModel currentBooking;
    private LoadingDialog loader;
    
    private String customerPhone = "";
    private String helperPhone = "";
    private String phoneToCall = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityBookingDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        loader = new LoadingDialog(this);
        bookingId = getIntent().getStringExtra("bookingId");

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (bookingId == null) {
            finish();
            return;
        }

        binding.backArrow.setOnClickListener(v -> finish());
        
        fetchUserRoleAndBookingDetails();
    }

    private void fetchUserRoleAndBookingDetails() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        loader.show();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        fetchBookingDetails();
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void fetchBookingDetails() {
        db.collection("bookings").document(bookingId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    currentBooking = documentSnapshot.toObject(BookingModel.class);
                    if (currentBooking != null) {
                        displayBookingData();
                        fetchServiceDetails(currentBooking.getServiceId());
                        fetchCustomerDetails(currentBooking.getCustomerId());
                        
                        if (currentBooking.getHelperId() != null && !currentBooking.getHelperId().isEmpty()) {
                            fetchHelperDetails(currentBooking.getHelperId());
                        } else {
                            binding.helperCard.setVisibility(View.GONE);
                            loader.dismiss();
                        }
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void displayBookingData() {
        SimpleDateFormat sdfDate = new SimpleDateFormat("MMM dd, yyyy", Locale.getDefault());
        SimpleDateFormat sdfTime = new SimpleDateFormat("hh:mm a", Locale.getDefault());

        if (currentBooking.getStartTime() != null) {
            binding.bookingDateValue.setText(sdfDate.format(currentBooking.getStartTime().toDate()));
            String timeRange = sdfTime.format(currentBooking.getStartTime().toDate());
            if (currentBooking.getEndTime() != null) {
                timeRange += " - " + sdfTime.format(currentBooking.getEndTime().toDate());
            }
            binding.bookingTimeValue.setText(timeRange);
        }

        binding.totalAmountPrice.setText(String.format(Locale.getDefault(), "₹%.2f", currentBooking.getTotalAmount()));
        
        double platformFee = 15.0; 
        double servicePrice = currentBooking.getTotalAmount() - platformFee;
        binding.servicePriceValue.setText(String.format(Locale.getDefault(), "₹%.2f", servicePrice));
        binding.platformFeePrice.setText(String.format(Locale.getDefault(), "₹%.2f", platformFee));
        binding.serviceLabel.setText(String.format(Locale.getDefault(), "Service Price (%.1f Hours)", currentBooking.getDuration()));

        String status = currentBooking.getStatus();
        binding.statusConfirmed.setText(status.toUpperCase());
        
        if (BookingStatus.PENDING.getValue().equals(status)) {
            binding.statusConfirmed.setBackgroundResource(R.drawable.status_pending_bg);
            binding.statusConfirmed.setTextColor(Color.parseColor("#B45309"));
        } else if (BookingStatus.CONFIRMED.getValue().equals(status)) {
            binding.statusConfirmed.setBackgroundResource(R.drawable.status_confirmed_bg);
            binding.statusConfirmed.setTextColor(Color.parseColor("#007AFF"));
        } else if (BookingStatus.ACTIVE.getValue().equals(status)) {
            binding.statusConfirmed.setBackgroundResource(R.drawable.status_confirmed_bg);
            binding.statusConfirmed.setTextColor(Color.parseColor("#007AFF"));
            binding.statusConfirmed.setText("IN PROGRESS");
        } else if (BookingStatus.COMPLETED.getValue().equals(status)) {
            binding.statusConfirmed.setBackgroundResource(R.drawable.status_completed_bg);
            binding.statusConfirmed.setTextColor(Color.parseColor("#047857"));
        } else if (BookingStatus.CANCELLED.getValue().equals(status)) {
            binding.statusConfirmed.setBackgroundResource(R.drawable.circle_red_bg);
            binding.statusConfirmed.setTextColor(Color.RED);
        }

        handleFeedbackVisibility();
        updateCommunicationButtons();
        setupButtons();
    }

    private void handleFeedbackVisibility() {
        String status = currentBooking.getStatus();
        boolean isCompleted = BookingStatus.COMPLETED.getValue().equalsIgnoreCase(status);

        if (!isCompleted || "helper".equals(userRole)) {
            binding.feedbackLayout.setVisibility(View.GONE);
            return;
        }

        if ("customer".equals(userRole)) {
            if (currentBooking.isRatingGiven()) {
                binding.feedbackLayout.setVisibility(View.GONE);
            } else {
                binding.feedbackLayout.setVisibility(View.VISIBLE);
                binding.ratingStarsLayout.setIsIndicator(false); // Make it editable
                binding.feedbackMessageInput.setEnabled(true);
                binding.submitFeedbackButton.setVisibility(View.VISIBLE);
                binding.submitFeedbackButton.setOnClickListener(v -> submitFeedback());
            }
        } else if ("admin".equals(userRole)) {
            if (currentBooking.isRatingGiven()) {
                binding.feedbackLayout.setVisibility(View.VISIBLE);
                binding.ratingStarsLayout.setIsIndicator(true); // Read-only
                binding.feedbackMessageInput.setEnabled(false);
                binding.submitFeedbackButton.setVisibility(View.GONE);
                fetchAndDisplayFeedback();
            } else {
                binding.feedbackLayout.setVisibility(View.GONE);
            }
        }
    }

    private void submitFeedback() {
        float rating = binding.ratingStarsLayout.getRating();
        String message = binding.feedbackMessageInput.getText().toString().trim();

        if (rating == 0) {
            Toast.makeText(this, "Please provide a rating", Toast.LENGTH_SHORT).show();
            return;
        }

        loader.show();
        String feedbackId = db.collection("feedbacks").document().getId();
        FeedbackModel feedback = new FeedbackModel(
                feedbackId,
                bookingId,
                currentBooking.getCustomerId(),
                rating,
                message,
                Timestamp.now()
        );

        db.collection("feedbacks").document(feedbackId).set(feedback)
                .addOnSuccessListener(aVoid -> {
                    db.collection("bookings").document(bookingId)
                            .update("ratingGiven", true)
                            .addOnSuccessListener(aVoid2 -> {
                                updateHelperJobStats(currentBooking.getHelperId(), rating);
                            })
                            .addOnFailureListener(e -> loader.dismiss());
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void updateHelperJobStats(String helperId, float newRating) {
        if (helperId == null || helperId.isEmpty()) {
            loader.dismiss();
            return;
        }

        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    HelperModel helper = documentSnapshot.toObject(HelperModel.class);
                    if (helper != null && helper.getJobDetails() != null) {
                        JobDetails details = getJobDetails(newRating, helper);

                        db.collection("helpers").document(helperId)
                                .update("jobDetails", details)
                                .addOnSuccessListener(aVoid -> {
                                    loader.dismiss();
                                    Toast.makeText(this, "Feedback submitted successfully",
                                            Toast.LENGTH_SHORT).show();
                                    currentBooking.setRatingGiven(true);
                                    handleFeedbackVisibility();
                                })
                                .addOnFailureListener(e -> loader.dismiss());
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    @NonNull
    private JobDetails getJobDetails(float newRating, HelperModel helper) {
        JobDetails details = helper.getJobDetails();

        int totalCount = details.getRatingTotalCount();
        double currentAverage = details.getRatingAverage();

        // Calculate new average
        double newAverage = ((currentAverage * totalCount) + newRating) / (totalCount + 1);

        // Update details
        details.setRatingTotalCount(totalCount + 1);
        details.setRatingAverage(newAverage);
        details.setResponseTime(1);
        return details;
    }

    private void fetchAndDisplayFeedback() {
        db.collection("feedbacks")
                .whereEqualTo("bookingId", bookingId)
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (!queryDocumentSnapshots.isEmpty()) {
                        FeedbackModel feedback = queryDocumentSnapshots.getDocuments().get(0).toObject(FeedbackModel.class);
                        if (feedback != null) {
                            binding.ratingStarsLayout.setRating(feedback.getRating());
                            binding.feedbackMessageInput.setText(feedback.getMessage());
                        }
                    }
                });
    }

    private void updateCommunicationButtons() {
        String status = currentBooking.getStatus();
        boolean isAccessible = BookingStatus.CONFIRMED.getValue().equals(status) || 
                             BookingStatus.ACTIVE.getValue().equals(status) ||
                             BookingStatus.COMPLETION_REQUESTED.getValue().equals(status);
        
        // Hide all by default
        binding.customerChatIcon.setVisibility(View.GONE);
        binding.customerCallIcon.setVisibility(View.GONE);
        binding.helperChatIcon.setVisibility(View.GONE);
        binding.helperCallIcon.setVisibility(View.GONE);

        if (isAccessible) {
            if ("customer".equals(userRole)) {
                // Show helper's contact options to customer
                binding.helperChatIcon.setVisibility(View.VISIBLE);
                binding.helperCallIcon.setVisibility(View.VISIBLE);
            } else if ("helper".equals(userRole)) {
                // Show customer's contact options to helper
                binding.customerChatIcon.setVisibility(View.VISIBLE);
                binding.customerCallIcon.setVisibility(View.VISIBLE);
            }
        }
    }

    private void setupButtons() {
        // Reset visibility
        binding.cancelBookingButton.setVisibility(View.GONE);
        binding.confirmBookingButton.setVisibility(View.GONE);
        binding.startBookingButton.setVisibility(View.GONE);
        binding.completeBookingButton.setVisibility(View.GONE);
        binding.actionButtonsLayout.setVisibility(View.VISIBLE);

        if (userRole == null || userRole.isEmpty()) return;

        String status = currentBooking.getStatus();

        switch (userRole) {
            case "admin":
                binding.actionButtonsLayout.setVisibility(View.GONE);
                break;
            case "customer":
                if (status.equals(BookingStatus.PENDING.getValue())) {
                    binding.cancelBookingButton.setVisibility(View.VISIBLE);
                } else {
                    binding.actionButtonsLayout.setVisibility(View.GONE);
                }
                break;
            case "helper":
                if (status.equals(BookingStatus.PENDING.getValue())) {
                    binding.cancelBookingButton.setVisibility(View.VISIBLE);
                    binding.confirmBookingButton.setVisibility(View.VISIBLE);
                } else if (status.equals(BookingStatus.CONFIRMED.getValue())) {
                    binding.startBookingButton.setVisibility(View.VISIBLE);
                } else if (status.equals(BookingStatus.ACTIVE.getValue())) {
                    binding.completeBookingButton.setVisibility(View.VISIBLE);
                } else {
                    binding.actionButtonsLayout.setVisibility(View.GONE);
                }
                break;
        }

        // Check if start button should be enabled prior to 30 minutes of booking time
        if (binding.startBookingButton.getVisibility() == View.VISIBLE) {
            long currentTime = System.currentTimeMillis();
            long startTime = currentBooking.getStartTime().toDate().getTime();
            long endTime = currentBooking.getEndTime().toDate().getTime();
            long thirtyMinutesInMillis = 30 * 60 * 1000;

            if (currentTime < (startTime - thirtyMinutesInMillis) || currentTime > endTime) {
                binding.startBookingButton.setEnabled(false);
                binding.startBookingButton.setAlpha(0.5f);
            } else {
                binding.startBookingButton.setEnabled(true);
                binding.startBookingButton.setAlpha(1.0f);
            }
        }

        binding.confirmBookingButton.setOnClickListener(v -> updateBookingStatus(BookingStatus.CONFIRMED.getValue()));
        
        binding.startBookingButton.setOnClickListener(v -> updateBookingStatus(BookingStatus.ACTIVE.getValue()));

        binding.cancelBookingButton.setOnClickListener(v -> {
            if ("customer".equals(userRole)) {
                updateBookingStatus(BookingStatus.CANCELLED.getValue());
            } else if ("helper".equals(userRole)) {
                SharedPreferences prefs = getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
                Set<String> rejectedIds = new HashSet<>(prefs.getStringSet("rejected_booking_ids", new HashSet<>()));
                rejectedIds.add(bookingId);
                prefs.edit().putStringSet("rejected_booking_ids", rejectedIds).apply();
                
                Toast.makeText(this, "Booking rejected", Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        binding.completeBookingButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, OTPVerificationActivity.class);
            intent.putExtra("bookingId", bookingId);
            intent.putExtra("customerPhone", customerPhone);
            startActivity(intent);
        });

        // Communication buttons click listeners
        View.OnClickListener chatListener = v -> {
            Intent intent;
            if ("customer".equals(userRole)) {
                intent = new Intent(this, CustomerDashboardActivity.class);
            } else {
                intent = new Intent(this, HelperDashboardActivity.class);
            }
            intent.putExtra("startChatFragment", true);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
        };

        binding.customerChatIcon.setOnClickListener(chatListener);
        binding.helperChatIcon.setOnClickListener(chatListener);

        binding.customerCallIcon.setOnClickListener(v -> checkPermissionAndCall(customerPhone));
        binding.helperCallIcon.setOnClickListener(v -> checkPermissionAndCall(helperPhone));
    }

    private void checkPermissionAndCall(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(this, "Phone number not available", Toast.LENGTH_SHORT).show();
            return;
        }
        phoneToCall = phoneNumber;
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST_CODE);
        } else {
            makePhoneCall(phoneNumber);
        }
    }

    private void makePhoneCall(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall(phoneToCall);
            } else {
                Toast.makeText(this, "Permission DENIED", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void updateBookingStatus(String newStatus) {
        String uid = mAuth.getUid();
        
        loader.show();
        if (newStatus.equals(BookingStatus.CONFIRMED.getValue())) {
            db.collection("bookings").document(bookingId)
                    .update("status", newStatus, "helperId", uid)
                    .addOnSuccessListener(aVoid -> {
                        currentBooking.setStatus(newStatus);
                        currentBooking.setHelperId(uid);
                        displayBookingData();
                        fetchHelperDetails(uid);
                        Toast.makeText(this, "Booking Confirmed", Toast.LENGTH_SHORT).show();
                        loader.dismiss();
                    })
                    .addOnFailureListener(e -> loader.dismiss());
        } else {
            db.collection("bookings").document(bookingId)
                    .update("status", newStatus)
                    .addOnSuccessListener(aVoid -> {
                        currentBooking.setStatus(newStatus);
                        displayBookingData();
                        loader.dismiss();
                        if (newStatus.equals(BookingStatus.CANCELLED.getValue())) {
                            Toast.makeText(this, "Booking Cancelled", Toast.LENGTH_SHORT).show();
                            finish();
                        }
                    })
                    .addOnFailureListener(e -> loader.dismiss());
        }
    }

    private void fetchServiceDetails(String serviceId) {
        db.collection("services").document(serviceId).get()
                .addOnSuccessListener(doc -> {
                    ServiceModel service = doc.toObject(ServiceModel.class);
                    if (service != null) {
                        binding.serviceTitle.setText(service.getName());
                        binding.serviceDescription.setText(service.getDescription());
                        Glide.with(this).load(service.getImage()).into(binding.serviceIcon);
                    }
                });
    }

    private void fetchCustomerDetails(String customerId) {
        db.collection("customers").document(customerId).get()
                .addOnSuccessListener(doc -> {
                    CustomerModel customer = doc.toObject(CustomerModel.class);
                    if (customer != null) {
                        customerPhone = customer.getPhone();
                        binding.customerName.setText(customer.getName());
                        UserAddress address = customer.getAddress();
                        if (address != null) {
                            binding.locationValue.setText(address.getAddressLine());
                            viewLocation(customer);
                        }
                        Glide.with(this).load(customer.getProfileImage()).placeholder(R.drawable.profile_placeholder).into(binding.customerProfileImage);
                    }
                });
    }

    private void viewLocation(CustomerModel customer) {
        binding.locationValue.setOnClickListener(v -> {
            if (customer.getLocation() != null) {
                String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(%s)",
                        customer.getLocation().getLatitude(), customer.getLocation().getLongitude(),
                        customer.getLocation().getLatitude(), customer.getLocation().getLongitude(), customer.getName());
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                intent.setPackage("com.google.android.apps.maps");
                v.getContext().startActivity(intent);
            }
        });
    }

    private void fetchHelperDetails(String helperId) {
        binding.helperCard.setVisibility(View.VISIBLE);
        binding.participantsTitle.setVisibility(View.VISIBLE);
        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(doc -> {
                    HelperModel helper = doc.toObject(HelperModel.class);
                    if (helper != null) {
                        helperPhone = helper.getPhone();
                        binding.helperName.setText(helper.getName());
                        binding.helperRole.setText("Service Helper");
                        Glide.with(this).load(helper.getProfileImage()).placeholder(R.drawable.profile_placeholder).into(binding.helperProfileImage);
                    }
                    loader.dismiss();
                })
                .addOnFailureListener(e -> loader.dismiss());
    }
}
