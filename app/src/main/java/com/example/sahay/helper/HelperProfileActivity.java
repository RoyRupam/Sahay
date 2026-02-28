package com.example.sahay.helper;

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
import com.example.sahay.databinding.ActivityHelperProfileBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.utils.UserStatus;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.List;

public class HelperProfileActivity extends AppCompatActivity {
    ActivityHelperProfileBinding binding;
    FirebaseFirestore db;
    HelperModel helper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityHelperProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        db = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String helperId = getIntent().getStringExtra("helperId");
        if (helperId != null) {
            fetchHelperDetails(helperId);
        } else {
            Toast.makeText(this, "Helper ID not found", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.backArrow.setOnClickListener(v -> finish());

        binding.acceptHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.APPROVED.getValue());
            binding.acceptHelperButton.setVisibility(View.GONE);
            binding.rejectHelperButton.setVisibility(View.GONE);
            binding.blockHelperButton.setVisibility(View.VISIBLE);
        });

        binding.rejectHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.REJECTED.getValue());
            binding.rejectHelperButton.setVisibility(View.GONE);
            binding.blockHelperButton.setVisibility(View.VISIBLE);
        });

        binding.blockHelperButton.setOnClickListener(v -> {
            updateHelperStatus(helper, UserStatus.BLOCKED.getValue());
            binding.blockHelperButton.setVisibility(View.GONE);
        });
    }

    private void fetchHelperDetails(String helperId) {
        db.collection("helpers").document(helperId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        helper = documentSnapshot.toObject(HelperModel.class);
                        if (helper != null) {
                            populateUi(helper);
                        }
                    } else {
                        Toast.makeText(this, "Helper not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error fetching details: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void populateUi(HelperModel helper) {
        // Basic Info
        binding.helperName.setText(helper.getName());
        binding.aboutTitle.setText("About " + helper.getName().split(" ")[0]);
        
        Glide.with(this)
                .load(helper.getProfileImage())
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.profileImage);

        if (helper.getJobDetails() != null) {
            binding.helperRating.setText(helper.getJobDetails().getRatingAverage() + " (" + helper.getJobDetails().getRatingTotalCount() + ")");
            // Stats (EXP, JOBS, RESPONSE - assuming these fields exist in your model or using defaults)
            // You might need to adjust these IDs based on your XML
            binding.experienceValue.setText(helper.getJobDetails().getExperience() + " Years");
            binding.jobsValue.setText(helper.getJobDetails().getJobsCompleted() + "+");
            binding.responseValue.setText("< " + helper.getJobDetails().getResponseTime() + " hr");

            binding.aboutText.setText(helper.getJobDetails().getJobDescription());

            // Skills Chips
            populateSkills(helper.getJobDetails().getWorkType());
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
    }

    private void populateSkills(List<String> skills) {
        binding.skillsContainer.removeAllViews();
        if (skills != null) {
            for (String skill : skills) {
                Chip chip = new Chip(this);
                chip.setText(skill);
                chip.setCheckable(true);
                chip.setClickable(true);
                // Style the chip as per your design
                binding.skillsContainer.addView(chip);
            }
        }
    }

    private void updateHelperStatus(HelperModel helper, String newStatus) {
        db.collection("helpers").document(helper.getHelperId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getApplicationContext(), "Helper " + newStatus, Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getApplicationContext(), "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}
