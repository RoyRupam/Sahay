package com.example.sahay.customer;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityScheduleBookingBinding;

import java.time.LocalDateTime;
import java.util.Calendar;

public class ScheduleBookingActivity extends AppCompatActivity {
    ActivityScheduleBookingBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityScheduleBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.backArrow.setOnClickListener(v -> finish());

        binding.confirmBookingButton.setOnClickListener(v -> {
            startActivity(new Intent(ScheduleBookingActivity.this, BookingSuccessActivity.class));
            finish();
        });

        Calendar calendar = Calendar.getInstance();
        long today = calendar.getTimeInMillis();
        binding.calendarView.setMinDate(today);

        calendar.add(Calendar.DAY_OF_MONTH, 7);
        long maxDate = calendar.getTimeInMillis();
        binding.calendarView.setMaxDate(maxDate);
    }
}