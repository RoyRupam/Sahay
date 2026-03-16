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
import com.google.firebase.Timestamp;

import java.text.SimpleDateFormat;
import java.util.Locale;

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

        fetchBookingDetails();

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

    private void fetchBookingDetails() {
        String serviceName = getIntent().getStringExtra("serviceName");
        double servicePrice = getIntent().getDoubleExtra("servicePrice", 0.0);
        Timestamp serviceTime = getIntent().getParcelableExtra("serviceTime");

        binding.serviceName.setText(serviceName);
        binding.servicePrice.setText(String.format(Locale.getDefault(), "₹%.2f", servicePrice));

        if (serviceTime != null) {
            // Format for schedule_date (e.g., Mon, Oct 24)
            SimpleDateFormat dateSdf = new SimpleDateFormat("EEE, MMM dd", Locale.getDefault());
            binding.scheduleDate.setText(dateSdf.format(serviceTime.toDate()));

            // Format for schedule_time (e.g., 10:00 AM)
            SimpleDateFormat timeSdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            binding.scheduleTime.setText(timeSdf.format(serviceTime.toDate()));
        }
    }
}
