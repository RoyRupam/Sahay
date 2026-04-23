package com.example.sahay.auth;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.admin.AdminDashboardActivity;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivitySplashBinding;
import com.example.sahay.helper.HelperDashboardActivity;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.FirebaseFirestore;

public class SplashActivity extends AppCompatActivity {
    private ActivitySplashBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private boolean hasRedirected = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        EdgeToEdge.enable(this);

        binding = ActivitySplashBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        binding.lottie.addAnimatorListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                decideNextScreen();
            }
        });
    }

    private void decideNextScreen() {

        if (hasRedirected) return;
        hasRedirected = true;

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser == null) {
            redirect(new Intent(this, LoginActivity.class));
            return;
        }

        db.collection("users")
                .document(currentUser.getUid())
                .get()
                .addOnSuccessListener(doc -> {

                    String userType = doc.getString("userType");
                    Intent intent;

                    if ("admin".equals(userType)) {
                        intent = new Intent(this, AdminDashboardActivity.class);
                    } else if ("helper".equals(userType)) {
                        checkHelperApproval(this, currentUser.getUid());
                        return;
                    } else if ("customer".equals(userType)) {
                        intent = new Intent(this, CustomerDashboardActivity.class);
                    } else {
                        intent = new Intent(this, LoginActivity.class);
                    }

                    redirect(intent);
                })
                .addOnFailureListener(e ->
                        redirect(new Intent(this, LoginActivity.class))
                );
    }

    private void checkHelperApproval(Context context, String uid) {
        db.collection("helpers")
                .document(uid)
                .get()
                .addOnSuccessListener(helperDoc -> {
                    if (helperDoc.exists()) {
                        String status = helperDoc.getString("status");
                        if (UserStatus.APPROVED.getValue().equalsIgnoreCase(status)) {
                            redirect(new Intent(context, HelperDashboardActivity.class));
                        } else {
                            redirect(new Intent(context, LoginActivity.class));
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

    private void redirect(Intent intent) {
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}