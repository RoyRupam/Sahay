package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.admin.AdminDashboardActivity;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityLoginBinding;

public class LoginActivity extends AppCompatActivity {
    ActivityLoginBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.loginButton.setOnClickListener(view -> {
            startActivity(new Intent(LoginActivity.this, AdminDashboardActivity.class));
            finish();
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
}