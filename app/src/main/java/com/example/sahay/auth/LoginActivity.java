package com.example.sahay.auth;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.admin.AdminDashboardActivity;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityLoginBinding;
import com.example.sahay.helper.HelperDashboardActivity;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.RegistrationValidation;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.passwordVisibility.setOnClickListener(v -> {
            if (binding.passwordInput.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                binding.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.passwordVisibility.setImageResource(R.drawable.ic_lock_open);
            } else {
                binding.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.passwordVisibility.setImageResource(R.drawable.ic_lock);
            }
            binding.passwordInput.setTypeface(Typeface.SANS_SERIF);
            binding.passwordInput.setSelection(binding.passwordInput.getText().length());
        });

        binding.forgotPassword.setOnClickListener(view -> {
            String email = binding.emailInput.getText().toString().trim();

            if (!RegistrationValidation.isValidEmail(email)) {
                Toast.makeText(this, "Enter valid email", Toast.LENGTH_SHORT).show();
                return;
            }

            loader.show();
            mAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        loader.dismiss();
                        if (task.isSuccessful()) {
                            Toast.makeText(this, "Reset link sent to email", Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
                        }
                    });
        });

        binding.loginButton.setOnClickListener(view -> {
            String email = binding.emailInput.getText().toString().trim();
            String password = binding.passwordInput.getText().toString().trim();

            if (!RegistrationValidation.isValidEmail(email)) {
                binding.emailInput.setError("Invalid email");
                return;
            }

            if (!RegistrationValidation.isValidPassword(password)) {
                binding.passwordInput.setError("Invalid password");
                return;
            }

            performLogin(email, password);
        });

        binding.registerCustomer.setOnClickListener(view -> {
            startActivity(new Intent(LoginActivity.this, CustomerRegistrationActivity.class));
        });

        binding.registerHelper.setOnClickListener(view -> {
            startActivity(new Intent(LoginActivity.this, HelperRegistrationActivity.class));
        });
    }

    private void performLogin(String email, String password) {
        loader.show();
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    checkUserTypeAndStatus(uid);
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    binding.passwordInput.setError("Login failed: " + e.getMessage());
                });
    }

    private void checkUserTypeAndStatus(String uid) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        loader.dismiss();
                        mAuth.signOut();
                        return;
                    }

                    String userType = doc.getString("userType");
                    if ("helper".equals(userType)) {
                        checkHelperApproval(uid);
                    } else {
                        loader.dismiss();
                        navigateToDashboard(userType);
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void checkHelperApproval(String uid) {
        db.collection("helpers")
                .document(uid)
                .get()
                .addOnSuccessListener(helperDoc -> {
                    loader.dismiss();
                    if (helperDoc.exists()) {
                        String status = helperDoc.getString("status");
                        if (UserStatus.APPROVED.getValue().equalsIgnoreCase(status)) {
                            navigateToDashboard("helper");
                        } else {
                            Toast.makeText(this, "your account status: " + (status != null ? status : "pending"), Toast.LENGTH_LONG).show();
                            mAuth.signOut();
                        }
                    } else {
                        mAuth.signOut();
                        Toast.makeText(this, "Helper record not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    mAuth.signOut();
                    Toast.makeText(this, "Error checking status", Toast.LENGTH_SHORT).show();
                });
    }

    private void navigateToDashboard(String userType) {
        Intent intent;
        switch (userType) {
            case "admin":
                intent = new Intent(this, AdminDashboardActivity.class);
                break;
            case "helper":
                intent = new Intent(this, HelperDashboardActivity.class);
                break;
            case "customer":
                intent = new Intent(this, CustomerDashboardActivity.class);
                break;
            default:
                Toast.makeText(getApplicationContext(), "Bad Request", Toast.LENGTH_SHORT).show();
                mAuth.signOut();
                return;
        }
        startActivity(intent);
        finish();
    }
}
