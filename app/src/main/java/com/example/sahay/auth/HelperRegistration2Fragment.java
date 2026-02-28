package com.example.sahay.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentHelperRegistration2Binding;
import com.example.sahay.models.JobDetails;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.RegistrationValidation;
import com.google.firebase.Timestamp;

import java.util.ArrayList;
import java.util.List;

public class HelperRegistration2Fragment extends Fragment {
    private FragmentHelperRegistration2Binding binding;
    private final List<ServiceModel> selectedSkillsList = new ArrayList<>();
    private ServiceAdapter skillsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHelperRegistration2Binding.inflate(inflater, container, false);

        setupRecyclerView();

        binding.addSkillButton.setOnClickListener(v -> showAddSkillBottomSheet());
        binding.addSkillMessage.setOnClickListener(v -> showAddSkillBottomSheet());

        return binding.getRoot();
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
        binding.skillsRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.skillsRecyclerView.setAdapter(skillsAdapter);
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
        bottomSheet.show(getParentFragmentManager(), "AddSkillBottomSheet");
    }

    public boolean validateFields() {
        String experience = binding.experienceInput.getText().toString().trim();
        String description = binding.jobDescriptionInput.getText().toString().trim();

        boolean isValid = true;

        if (selectedSkillsList.isEmpty()) {
            Toast.makeText(getContext(), "Please select at least one skill", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!RegistrationValidation.isValidExperience(experience)) {
            binding.experienceInput.setError("Please enter valid years of experience (0-50)");
            isValid = false;
        }

        if (!RegistrationValidation.isValidDescription(description)) {
            binding.jobDescriptionInput.setError("Description must be at least 20 characters");
            isValid = false;
        }

        return isValid;
    }

    public JobDetails getJobDetails() {
        String description = binding.jobDescriptionInput.getText().toString().trim();
        int experience = Integer.parseInt(binding.experienceInput.getText().toString().trim());
        
        List<String> workTypes = new ArrayList<>();
        for (ServiceModel service : selectedSkillsList) {
            workTypes.add(service.getName());
        }

        JobDetails details = new JobDetails();
        details.setJobDescription(description);
        details.setExperience(experience);
        details.setWorkType(workTypes);
        details.setRatingAverage(0.0);
        details.setRatingTotalCount(0);
        details.setJobsCompleted(0);
        details.setResponseTime(0);
        details.setCreatedAt(Timestamp.now());
        
        return details;
    }
}