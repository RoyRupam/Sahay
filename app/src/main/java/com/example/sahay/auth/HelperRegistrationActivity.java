package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;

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
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.JobDetails;
import com.example.sahay.models.UserAddress;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.LocationHelper;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;

import java.util.HashMap;
import java.util.Map;

public class HelperRegistrationActivity extends AppCompatActivity {

    private ActivityHelperRegistrationBinding binding;
    private int currentStep = 1;
    private HelperModel helperModel;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String userPassword;
    private HelperRegistration1Fragment step1Fragment;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityHelperRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        helperModel = new HelperModel();
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);

            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean isKeyboardVisible = imeInsets.bottom > 0;

            binding.divider.setVisibility(isKeyboardVisible ? View.GONE : View.VISIBLE);
            binding.submissionButton.setVisibility(isKeyboardVisible ? View.GONE : View.VISIBLE);

            binding.fragmentContainer.setPadding(
                    0,
                    0,
                    0,
                    isKeyboardVisible ? imeInsets.bottom : 0
            );

            return insets;
        });

        if (savedInstanceState == null) {
            step1Fragment = new HelperRegistration1Fragment();
            navigateToFragment(step1Fragment);
            updateUiForStep(1);
        }

        binding.progressBar.setMax(100);

        binding.submissionButton.setOnClickListener(v -> {
            Fragment currentFragment = getSupportFragmentManager().findFragmentById(R.id.fragment_container);
            if (currentStep == 1) {
                if (currentFragment instanceof HelperRegistration1Fragment) {
                    HelperRegistration1Fragment step1 = (HelperRegistration1Fragment) currentFragment;
                    if (step1.validateFields()) {
                        saveStep1Data(step1);
                        goToStep2();
                    }
                }
            } else if (currentStep == 2) {
                if (currentFragment instanceof HelperRegistration2Fragment) {
                    HelperRegistration2Fragment step2 = (HelperRegistration2Fragment) currentFragment;
                    if (step2.validateFields()) {
                        saveStep2Data(step2);
                        startRegistrationFlow();
                    }
                }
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

    private void saveStep1Data(HelperRegistration1Fragment fragment) {
        Map<String, Object> info = fragment.getHelperBasicInfo();
        helperModel.setName((String) info.get("name"));
        helperModel.setPhone((String) info.get("phone"));
        helperModel.setEmail((String) info.get("email"));
        this.userPassword = (String) info.get("password");
        helperModel.setAddress((UserAddress) info.get("address"));
    }

    private void saveStep2Data(HelperRegistration2Fragment fragment) {
        JobDetails details = fragment.getJobDetails();
        helperModel.setJobDetails(details);
    }

    private void startRegistrationFlow() {
        loader.show();
        binding.submissionButton.setEnabled(false);
        binding.submissionButton.setText("Resolving Location...");

        // Use resolveLocation from Step 1 Fragment
        if (step1Fragment != null) {
            step1Fragment.resolveLocation(new LocationHelper.GeocodeCallback() {
                @Override
                public void onSuccess(GeoPoint geoPoint) {
                    helperModel.setLocation(geoPoint);
                    uploadHelperData();
                }

                @Override
                public void onFailure(String message) {
                    loader.dismiss();
                    binding.submissionButton.setEnabled(true);
                    binding.submissionButton.setText("Join Sahay");
                    Toast.makeText(HelperRegistrationActivity.this, "Location error: " + message, Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    private void uploadHelperData() {
        binding.submissionButton.setText("Registering...");

        helperModel.setStatus(UserStatus.PENDING.getValue());
        helperModel.setAvailability(true);
        helperModel.setCreatedAt(Timestamp.now());

        mAuth.createUserWithEmailAndPassword(helperModel.getEmail(), userPassword)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();

                    Map<String, Object> userMap = new HashMap<>();
                    userMap.put("uid", uid);
                    userMap.put("userType", "helper");
                    userMap.put("createdAt", Timestamp.now());

                    db.collection("users").document(uid).set(userMap);

                    helperModel.setHelperId(uid);

                    db.collection("helpers").document(uid)
                            .set(helperModel)
                            .addOnSuccessListener(aVoid -> {
                                loader.dismiss();
                                updateUiForStep(3);
                                userPassword = null;
                            })
                            .addOnFailureListener(e -> {
                                loader.dismiss();
                                binding.submissionButton.setEnabled(true);
                                binding.submissionButton.setText("Join Sahay");
                                Toast.makeText(this, "Firestore Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                            });
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    binding.submissionButton.setEnabled(true);
                    binding.submissionButton.setText("Join Sahay");
                    Toast.makeText(this, "Auth Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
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
            binding.progressBar.setProgress(75, true);
            binding.submissionButton.setText("Join Sahay");
        } else if (step == 3) {
            binding.progressBar.setProgress(100, true);
            new Handler().postDelayed(() -> {
                Intent intent = new Intent(HelperRegistrationActivity.this, HelperRegistrationSuccessActivity.class);
                startActivity(intent);
                finish();
            }, 600);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        LocationHelper.forwardPermissionResult(requestCode, grantResults);
    }

    private void goToStep1() {
        currentStep = 1;
        navigateToFragment(step1Fragment);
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
            finish();
        }
    }
}
