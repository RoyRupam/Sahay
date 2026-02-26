package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityHelperRegistrationSuccessBinding;
import com.example.sahay.helper.HelperDashboardActivity;

public class HelperRegistrationSuccessActivity extends AppCompatActivity {
    ActivityHelperRegistrationSuccessBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityHelperRegistrationSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.backToLoginButton.setOnClickListener(view -> {
            startActivity(new Intent(HelperRegistrationSuccessActivity.this, HelperDashboardActivity.class));
            finish();
        });
    }
}