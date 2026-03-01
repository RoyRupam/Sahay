package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.admin.AdminDashboardActivity;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityLoginBinding;
import com.example.sahay.helper.HelperDashboardActivity;
import com.example.sahay.utils.RegistrationValidation;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

public class LoginActivity extends AppCompatActivity {
    ActivityLoginBinding binding;
    private FirebaseAuth mAuth;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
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
            finish();
        });

        binding.registerHelper.setOnClickListener(view -> {
            startActivity(new Intent(LoginActivity.this, HelperRegistrationActivity.class));
            finish();
        });
    }

    private void performLogin(String email, String password) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnSuccessListener(authResult -> {
                    String uid = authResult.getUser().getUid();
                    checkUserTypeAndStatus(uid);
                })
                .addOnFailureListener(e -> {
                    binding.passwordInput.setError("Login failed: " + e.getMessage());
                });
    }

    private void checkUserTypeAndStatus(String uid) {
        db.collection("users")
                .document(uid)
                .get()
                .addOnSuccessListener(doc -> {
                    if (!doc.exists()) {
                        mAuth.signOut();
                        return;
                    }

                    String userType = doc.getString("userType");
                    if ("helper".equals(userType)) {
                        checkHelperApproval(uid);
                    } else {
                        navigateToDashboard(userType);
                    }
                });
    }

    private void checkHelperApproval(String uid) {
        db.collection("helpers")
                .document(uid)
                .get()
                .addOnSuccessListener(helperDoc -> {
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
