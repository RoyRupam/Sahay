package com.example.sahay.helper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.customer.ScheduleBookingActivity;
import com.example.sahay.databinding.ActivityHelperProfileBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.JobDetails;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.UserStatus;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class HelperProfileActivity extends AppCompatActivity {
    ActivityHelperProfileBinding binding;
    FirebaseFirestore db;
    HelperModel helper;
    private LoadingDialog loader;
    private boolean isDescriptionExpanded = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityHelperProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String helperId = getIntent().getStringExtra("helperId");
        String userType = getIntent().getStringExtra("userType");

        // Hide admin layout if user is a customer
        if ("customer".equals(userType)) {
            binding.adminButtonsLayout.setVisibility(View.GONE);
            binding.bookNowButton.setVisibility(View.VISIBLE);
        } else {
            binding.adminButtonsLayout.setVisibility(View.VISIBLE);
            binding.bookNowButton.setVisibility(View.GONE);
        }

        if (helperId != null) {
            fetchHelperDetails(helperId);
        } else {
            Toast.makeText(this, "Helper ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.backArrow.setOnClickListener(v -> finish());
        
        // Customer button
        binding.bookNowButton.setOnClickListener(v -> {
            handleBookNowClick();
        });
        
        // Admin buttons
        binding.acceptHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.APPROVED.getValue());
        });

        binding.rejectHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.REJECTED.getValue());
        });

        binding.blockHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.BLOCKED.getValue());
        });

        binding.readMoreText.setOnClickListener(v -> toggleDescription());
    }

    private void toggleDescription() {
        if (isDescriptionExpanded) {
            // Collapse
            binding.aboutText.setMaxLines(2);
            binding.readMoreText.setText("Read More");
            binding.readMoreText.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.arrow_down_float, 0);
        } else {
            // Expand
            binding.aboutText.setMaxLines(Integer.MAX_VALUE);
            binding.readMoreText.setText("Read Less");
            binding.readMoreText.setCompoundDrawablesWithIntrinsicBounds(0, 0, android.R.drawable.arrow_up_float, 0);
        }
        isDescriptionExpanded = !isDescriptionExpanded;
    }

    private void fetchHelperDetails(String helperId) {
        loader.show();
        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    loader.dismiss();
                    if (documentSnapshot.exists()) {
                        helper = documentSnapshot.toObject(HelperModel.class);
                        if (helper != null) {
                            populateUi(helper);
                        }
                    } else {
                        Toast.makeText(this, "Helper not found",
                                Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error fetching details: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }

    private void populateUi(HelperModel helper) {
        // Basic Info
        binding.helperName.setText(helper.getName());
        binding.aboutTitle.setText("About " + helper.getName().split(" ")[0]);
        
        Glide.with(this)
                .load(helper.getProfileImage())
                .placeholder(R.drawable.profile_placeholder)
                .into(binding.profileImage);

        if (helper.getJobDetails() != null) {
            JobDetails jobDetails = helper.getJobDetails();

            binding.helperRating.setText(jobDetails.getRatingAverage() + " (" + jobDetails.getRatingTotalCount() + ")");
            
            String joinDate = "";
            if (helper.getCreatedAt() != null) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
                joinDate = sdf.format(helper.getCreatedAt().toDate());
            }
            binding.helperStatus.setText("Verified Professional • Joined Sahay in " + joinDate);
            
            binding.experienceValue.setText(jobDetails.getExperience() + " Years");
            binding.jobsValue.setText(jobDetails.getJobsCompleted() + "+");
            binding.responseValue.setText("< " + jobDetails.getResponseTime() + " hr");

            binding.aboutText.setText(jobDetails.getJobDescription());
            binding.aboutText.setMaxLines(2);
            isDescriptionExpanded = false;

            // Skills Chips
            populateSkills(jobDetails.getWorkType());
        }

        // Contact Information
        binding.phoneNumberText.setText(helper.getPhone());
        binding.emailText.setText(helper.getEmail());
        if (helper.getAddress() != null) {
            String fullAddress = helper.getAddress().getAddressLine() + ", " + 
                                helper.getAddress().getCity() + ", " + 
                                helper.getAddress().getState();
            binding.addressText.setText(fullAddress);
        }

        // Admin layout button states based on helper status
        if (helper.getStatus() != null) {
            if (helper.getStatus().equals(UserStatus.APPROVED.getValue())) {
                binding.acceptHelperButton.setVisibility(View.GONE);
                binding.rejectHelperButton.setVisibility(View.GONE);
                binding.blockHelperButton.setVisibility(View.VISIBLE);
            } else if (helper.getStatus().equals(UserStatus.PENDING.getValue())) {
                binding.acceptHelperButton.setVisibility(View.VISIBLE);
                binding.rejectHelperButton.setVisibility(View.VISIBLE);
                binding.blockHelperButton.setVisibility(View.GONE);
            } else if (helper.getStatus().equals(UserStatus.REJECTED.getValue()) || helper.getStatus().equals(UserStatus.BLOCKED.getValue())) {
                binding.acceptHelperButton.setVisibility(View.VISIBLE);
                binding.rejectHelperButton.setVisibility(View.GONE);
                binding.blockHelperButton.setVisibility(View.GONE);
            }
        }
    }

    private void populateSkills(List<String> skills) {
        binding.skillsContainer.removeAllViews();
        if (skills != null) {
            for (String skill : skills) {
                Chip chip = new Chip(this);
                chip.setText(skill);
                chip.setCheckable(true);
                chip.setClickable(true);
                binding.skillsContainer.addView(chip);
            }
        }
    }

    private void updateHelperStatus(HelperModel helper, String newStatus) {
        loader.show();
        db.collection("helpers").document(helper.getHelperId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    loader.dismiss();
                    Toast.makeText(getApplicationContext(), "Helper " + newStatus, Toast.LENGTH_SHORT).show();
                    // Update local object and UI
                    helper.setStatus(newStatus);
                    populateUi(helper);
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(getApplicationContext(), "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void handleBookNowClick() {
        int checkedChipId = binding.skillsContainer.getCheckedChipId();
        if (checkedChipId == View.NO_ID) {
            Toast.makeText(this, "Please select a service to proceed", Toast.LENGTH_SHORT).show();
            return;
        }
        if (helper == null) return;
        Chip selectedChip = findViewById(checkedChipId);
        String serviceName = selectedChip.getText().toString();
        
        loader.show();
        // Fetch service price from Firestore before navigating
        db.collection("services").whereEqualTo("name", serviceName).limit(1).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    loader.dismiss();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        String serviceId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        Long priceLong = queryDocumentSnapshots.getDocuments().get(0).getLong("price");
                        int price = (priceLong != null) ? priceLong.intValue() : 0;

                        Intent intent = new Intent(this, ScheduleBookingActivity.class);
                        intent.putExtra("helperId", helper.getHelperId());
                        intent.putExtra("serviceId", serviceId);
                        intent.putExtra("serviceName", serviceName);
                        intent.putExtra("servicePrice", price);
                        startActivity(intent);
                    } else {
                        Toast.makeText(this, "Service price not available", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
