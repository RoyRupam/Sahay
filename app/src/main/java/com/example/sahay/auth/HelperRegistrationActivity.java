package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityHelperRegistrationBinding;
import com.example.sahay.utils.LocationHelper;

public class HelperRegistrationActivity extends AppCompatActivity {

    private ActivityHelperRegistrationBinding binding;
    private int currentStep = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityHelperRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState == null) {
            navigateToFragment(new HelperRegistration1Fragment());
            updateUiForStep(1);
        }

        binding.progressBar.setMax(100);

        binding.submissionButton.setOnClickListener(v -> {
            if (currentStep == 1) {
                goToStep2();
            } else {
                updateUiForStep(-1);
            }
        });

        binding.backArrow.setOnClickListener(v -> onBackArrowPressed());
        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        onBackArrowPressed();
                    }
                });
    }

    public void navigateToFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.commit();
    }

    private void updateUiForStep(int step) {
        if (step == 1) {
            binding.stepText.setText("Step 1: Personal Details");
            binding.stepCount.setText("1 of 2");
            binding.progressBar.setProgress(50, true);
            binding.submissionButton.setText("Next");
        } else if (step == 2) {
            binding.stepText.setText("Step 2: Professional Profile");
            binding.stepCount.setText("2 of 2");
            binding.progressBar.setProgress(100, true);
            binding.submissionButton.setText("Join Sahay");
        } else {
            Intent intent = new Intent(HelperRegistrationActivity.this, HelperRegistrationSuccessActivity.class);
            startActivity(intent);
            finish();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        LocationHelper.forwardPermissionResult(requestCode, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        LocationHelper.forwardActivityResult(requestCode, resultCode);
    }

    private void goToStep1() {
        currentStep = 1;
        navigateToFragment(new HelperRegistration1Fragment());
        updateUiForStep(1);
    }

    private void goToStep2() {
        currentStep = 2;
        navigateToFragment(new HelperRegistration2Fragment());
        updateUiForStep(2);
    }

    public void onBackArrowPressed() {
        if (currentStep == 2) {
            goToStep1();
        } else {
            // Exit to login
            Intent intent = new Intent(HelperRegistrationActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        }
    }
}