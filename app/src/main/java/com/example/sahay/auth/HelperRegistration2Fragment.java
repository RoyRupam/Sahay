package com.example.sahay.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.sahay.databinding.FragmentHelperRegistration2Binding;
import com.example.sahay.utils.AddSkillBottomSheet;

public class HelperRegistration2Fragment extends Fragment {
    private FragmentHelperRegistration2Binding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHelperRegistration2Binding.inflate(inflater, container, false);

        binding.addSkillButton.setOnClickListener(v -> {
            AddSkillBottomSheet addSkillBottomSheet = new AddSkillBottomSheet();
            addSkillBottomSheet.show(getParentFragmentManager(), addSkillBottomSheet.getTag());
        });

        binding.addSkillMessage.setOnClickListener(v -> {
            AddSkillBottomSheet addSkillBottomSheet = new AddSkillBottomSheet();
            addSkillBottomSheet.show(getParentFragmentManager(), addSkillBottomSheet.getTag());
        });

        return binding.getRoot();
    }
}