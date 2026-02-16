package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityBookingSuccessBinding;

public class BookingSuccessActivity extends AppCompatActivity {
    ActivityBookingSuccessBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityBookingSuccessBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.goToMyBookingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(BookingSuccessActivity.this, CustomerDashboardActivity.class);
            intent.putExtra("startBookingFragment", true);
            startActivity(intent);
            finishAffinity();
        });

        binding.backToHomeText.setOnClickListener(v -> {
            startActivity(new Intent(BookingSuccessActivity.this, CustomerDashboardActivity.class));
            finishAffinity();
        });

    }
}