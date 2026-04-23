package com.example.sahay.profile_settings;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.auth.AddSkillBottomSheet;
import com.example.sahay.databinding.ActivityEditJobDetailsBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.JobDetails;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.RegistrationValidation;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class EditJobDetailsActivity extends AppCompatActivity {

    private ActivityEditJobDetailsBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private final List<ServiceModel> selectedSkillsList = new ArrayList<>();
    private ServiceAdapter skillsAdapter;
    private JobDetails currentJobDetails;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityEditJobDetailsBinding.inflate(getLayoutInflater());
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
        fetchHelperJobDetails();

        binding.backArrow.setOnClickListener(v -> finish());
        binding.cancelButton.setOnClickListener(v -> finish());
        binding.addSkillButton.setOnClickListener(v -> showAddSkillBottomSheet());
        binding.addSkillMessage.setOnClickListener(v -> showAddSkillBottomSheet());

        binding.saveButton.setOnClickListener(v -> {
            if (validateFields()) {
                saveJobDetails();
            }
        });
    }

    private void setupRecyclerView() {
        skillsAdapter = new ServiceAdapter(selectedSkillsList, false, service -> {
            int position = selectedSkillsList.indexOf(service);
            if (position != -1) {
                selectedSkillsList.remove(position);
                skillsAdapter.notifyDataSetChanged();
                
                if (selectedSkillsList.isEmpty()) {
                    binding.addSkillMessage.setVisibility(View.VISIBLE);
                    binding.skillsRecyclerView.setVisibility(View.GONE);
                }
            }
        });
        binding.skillsRecyclerView.setLayoutManager(new GridLayoutManager(this, 3));
        binding.skillsRecyclerView.setAdapter(skillsAdapter);
    }

    private void fetchHelperJobDetails() {
        String uid = mAuth.getUid();
        if (uid == null) return;

        loader.show();
        db.collection("helpers").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (binding == null) {
                        loader.dismiss();
                        return;
                    }
                    HelperModel helper = documentSnapshot.toObject(HelperModel.class);
                    if (helper != null && helper.getJobDetails() != null) {
                        currentJobDetails = helper.getJobDetails();
                        populateUi(currentJobDetails);
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void populateUi(JobDetails details) {
        binding.experienceInput.setText(String.valueOf(details.getExperience()));
        binding.jobDescriptionInput.setText(details.getJobDescription());

        List<String> workTypes = details.getWorkType();
        if (workTypes != null && !workTypes.isEmpty()) {
            fetchServiceModels(workTypes);
        } else {
            loader.dismiss();
        }
    }

    private void fetchServiceModels(List<String> workTypes) {
        db.collection("services")
                .whereIn("name", workTypes)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        loader.dismiss();
                        return;
                    }
                    selectedSkillsList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        selectedSkillsList.add(doc.toObject(ServiceModel.class));
                    }
                    if (!selectedSkillsList.isEmpty()) {
                        binding.addSkillMessage.setVisibility(View.GONE);
                        binding.skillsRecyclerView.setVisibility(View.VISIBLE);
                        skillsAdapter.notifyDataSetChanged();
                    }
                    loader.dismiss();
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void showAddSkillBottomSheet() {
        AddSkillBottomSheet bottomSheet = new AddSkillBottomSheet();
        bottomSheet.setAlreadySelectedSkills(selectedSkillsList);
        bottomSheet.setOnSkillsSelectedListener(newSkills -> {
            if (newSkills != null && !newSkills.isEmpty()) {
                selectedSkillsList.addAll(newSkills);
                skillsAdapter.notifyDataSetChanged();
                binding.addSkillMessage.setVisibility(View.GONE);
                binding.skillsRecyclerView.setVisibility(View.VISIBLE);
            }
        });
        bottomSheet.show(getSupportFragmentManager(), "AddSkillBottomSheet");
    }

    private boolean validateFields() {
        String experience = binding.experienceInput.getText().toString().trim();
        String description = binding.jobDescriptionInput.getText().toString().trim();

        if (selectedSkillsList.isEmpty()) {
            Toast.makeText(this, "Please select at least one skill", Toast.LENGTH_SHORT).show();
            return false;
        }

        if (!RegistrationValidation.isValidExperience(experience)) {
            binding.experienceInput.setError("Please enter valid years of experience (0-50)");
            return false;
        }

        if (!RegistrationValidation.isValidDescription(description)) {
            binding.jobDescriptionInput.setError("Description must be at least 20 characters");
            return false;
        }

        return true;
    }

    private void saveJobDetails() {
        loader.show();
        binding.saveButton.setEnabled(false);
        binding.saveButton.setText("Saving...");

        List<String> workTypes = new ArrayList<>();
        for (ServiceModel service : selectedSkillsList) {
            workTypes.add(service.getName());
        }

        currentJobDetails.setJobDescription(binding.jobDescriptionInput.getText().toString().trim());
        currentJobDetails.setExperience(Integer.parseInt(binding.experienceInput.getText().toString().trim()));
        currentJobDetails.setWorkType(workTypes);

        db.collection("helpers").document(mAuth.getUid())
                .update("jobDetails", currentJobDetails)
                .addOnSuccessListener(aVoid -> {
                    loader.dismiss();
                    Toast.makeText(this, "Job details updated successfully",
                            Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    binding.saveButton.setEnabled(true);
                    binding.saveButton.setText("Save Changes");
                    Toast.makeText(this, "Failed to update: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
