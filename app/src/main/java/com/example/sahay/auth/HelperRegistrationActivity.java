package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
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
        }

        binding.submissionButton.setOnClickListener(v -> {
            if (currentStep == 1) {
                navigateToFragment(new HelperRegistration2Fragment());
                currentStep = 2;
                updateUiForStep(2);
            } else {
                startActivity(new Intent(HelperRegistrationActivity.this, HelperRegistrationSuccessActivity.class));
                finish();
            }
        });
    }

    public void navigateToFragment(Fragment fragment) {
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(R.id.fragment_container, fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    private void updateUiForStep(int step) {
        if (step == 2) {
            binding.stepText.setText("Step 2: Professional Profile");
            binding.stepCount.setText("2 of 2");
            binding.progressBar.setProgress(100);
            binding.submissionButton.setText("Join Sahay");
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
}