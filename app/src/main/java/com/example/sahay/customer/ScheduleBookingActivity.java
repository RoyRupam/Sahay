package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityScheduleBookingBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ScheduleBookingActivity extends AppCompatActivity {
    ActivityScheduleBookingBinding binding;
    private String selectedTimeSlot = "";
    private long selectedDateMillis;
    private String helperId = "";
    private String serviceId = "";
    private String serviceName = "";
    private int hourlyRate = 0;
    private double selectedDuration = 1.0;
    private final int platformFee = 15;
    
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityScheduleBookingBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        helperId = getIntent().getStringExtra("helperId");
        serviceId = getIntent().getStringExtra("serviceId");
        serviceName = getIntent().getStringExtra("serviceName");
        hourlyRate = getIntent().getIntExtra("servicePrice", 0);

        binding.cleaningServiceName.setText(serviceName + " ");
        updateBillDetails();
        
        setupCalendar();
        setupArrivalWindows();
        setupSlider();

        binding.backArrow.setOnClickListener(v -> finish());

        binding.confirmBookingButton.setOnClickListener(v -> {
            if (selectedTimeSlot.isEmpty()) {
                Toast.makeText(this, "Please select a time slot", Toast.LENGTH_SHORT).show();
                return;
            }
            createBookingInFirestore();
        });

        // Initial check for today's time windows
        updateArrivalWindowStates();
    }

    private void createBookingInFirestore() {
        if (mAuth.getCurrentUser() == null) return;
        
        binding.confirmBookingButton.setEnabled(false);
        binding.confirmBookingButton.setText("Processing...");

        try {
            String bookingId = db.collection("bookings").document().getId();
            String customerId = mAuth.getCurrentUser().getUid();
            
            Calendar startCal = Calendar.getInstance();
            startCal.setTimeInMillis(selectedDateMillis);
            
            SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            Date timeDate = timeFormat.parse(selectedTimeSlot);
            if (timeDate != null) {
                Calendar timeCal = Calendar.getInstance();
                timeCal.setTime(timeDate);
                startCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY));
                startCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE));
                startCal.set(Calendar.SECOND, 0);
                startCal.set(Calendar.MILLISECOND, 0);
            }

            Timestamp startTime = new Timestamp(startCal.getTime());

            Calendar endCal = (Calendar) startCal.clone();
            int minutesToAdd = (int) (selectedDuration * 60);
            endCal.add(Calendar.MINUTE, minutesToAdd);
            Timestamp endTime = new Timestamp(endCal.getTime());

            double totalAmount = (selectedDuration * hourlyRate) + platformFee;

            BookingModel booking = new BookingModel(
                    bookingId,
                    customerId,
                    (helperId != null && !helperId.isEmpty()) ? helperId : null,
                    serviceId,
                    startTime,
                    endTime,
                    selectedDuration,
                    BookingStatus.PENDING.getValue(),
                    totalAmount,
                    false,
                    Timestamp.now()
            );

            db.collection("bookings").document(bookingId)
                    .set(booking)
                    .addOnSuccessListener(aVoid -> {
                        Intent intent = new Intent(ScheduleBookingActivity.this, BookingSuccessActivity.class);
                        intent.putExtra("serviceName", serviceName);
                        intent.putExtra("servicePrice", totalAmount);
                        intent.putExtra("serviceTime", startTime);
                        startActivity(intent);
                        finish();
                    })
                    .addOnFailureListener(e -> {
                        binding.confirmBookingButton.setEnabled(true);
                        binding.confirmBookingButton.setText("Confirm Booking");
                        Toast.makeText(this, "Booking failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    });

        } catch (ParseException e) {
            binding.confirmBookingButton.setEnabled(true);
            binding.confirmBookingButton.setText("Confirm Booking");
            Toast.makeText(this, "Error parsing time: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void setupSlider() {
        binding.serviceDurationSlider.setValueFrom(1.0f);
        binding.serviceDurationSlider.setValueTo(4.0f);
        binding.serviceDurationSlider.setStepSize(0.5f);
        binding.serviceDurationSlider.setValue(1.0f);

        binding.serviceDurationSlider.addOnChangeListener((slider, value, fromUser) -> {
            selectedDuration = value;
            binding.serviceDurationText.setText(String.format(Locale.getDefault(), "%.1f %s", value, value == 1.0f ? "Hour" : "Hours"));
            updateBillDetails();
        });
    }

    private void updateBillDetails() {
        binding.cleaningServiceTimeAmount.setText(String.format(Locale.getDefault(), "(%.1fh × ₹%d)", selectedDuration, hourlyRate));
        double basePrice = selectedDuration * hourlyRate;
        binding.cleaningServicePrice.setText(String.format(Locale.getDefault(), "₹%.2f", basePrice));
        
        double totalPrice = basePrice + platformFee;
        binding.totalAmountPrice.setText(String.format(Locale.getDefault(), "₹%.2f", totalPrice));
    }

    private void setupCalendar() {
        Calendar calendar = Calendar.getInstance();
        selectedDateMillis = calendar.getTimeInMillis();
        binding.calendarView.setMinDate(selectedDateMillis);

        calendar.add(Calendar.DAY_OF_MONTH, 7);
        long maxDate = calendar.getTimeInMillis();
        binding.calendarView.setMaxDate(maxDate);

        binding.calendarView.setOnDateChangeListener((view, year, month, dayOfMonth) -> {
            Calendar selected = Calendar.getInstance();
            selected.set(year, month, dayOfMonth);
            selectedDateMillis = selected.getTimeInMillis();
            
            // Clear previous selection when date changes
            selectedTimeSlot = "";
            updateSelectedCard(""); 
            updateArrivalWindowStates();
        });
    }

    private void setupArrivalWindows() {
        binding.morningCard.setOnClickListener(v -> showTimeSelection("Morning"));
        binding.afternoonCard.setOnClickListener(v -> showTimeSelection("Afternoon"));
        binding.eveningCard.setOnClickListener(v -> showTimeSelection("Evening"));
    }

    private void updateArrivalWindowStates() {
        Calendar current = Calendar.getInstance();
        Calendar selected = Calendar.getInstance();
        selected.setTimeInMillis(selectedDateMillis);

        boolean isToday = current.get(Calendar.YEAR) == selected.get(Calendar.YEAR) &&
                          current.get(Calendar.DAY_OF_YEAR) == selected.get(Calendar.DAY_OF_YEAR);

        if (isToday) {
            // Check Morning (Last slot 11:30 AM, disable if current > 11:00 AM)
            checkAndDisableCard(binding.morningCard, 11, 0);
            // Check Afternoon (Last slot 03:30 PM, disable if current > 03:00 PM)
            checkAndDisableCard(binding.afternoonCard, 15, 0);
            // Check Evening (Last slot 07:00 PM, disable if current > 06:30 PM)
            checkAndDisableCard(binding.eveningCard, 18, 30);
        } else {
            enableCard(binding.morningCard);
            enableCard(binding.afternoonCard);
            enableCard(binding.eveningCard);
        }
    }

    private void checkAndDisableCard(View card, int hour, int minute) {
        Calendar current = Calendar.getInstance();
        Calendar limit = Calendar.getInstance();
        limit.set(Calendar.HOUR_OF_DAY, hour);
        limit.set(Calendar.MINUTE, minute);
        limit.set(Calendar.SECOND, 0);

        if (current.after(limit)) {
            card.setEnabled(false);
            card.setAlpha(0.5f);
        } else {
            enableCard(card);
        }
    }

    private void enableCard(View card) {
        card.setEnabled(true);
        card.setAlpha(1.0f);
    }

    private void showTimeSelection(String window) {
        TimeSelectionBottomSheet bottomSheet = TimeSelectionBottomSheet.newInstance(window, selectedDateMillis);
        bottomSheet.setOnTimeSelectedListener(time -> {
            selectedTimeSlot = time;
            updateSelectedCard(window);
        });
        bottomSheet.show(getSupportFragmentManager(), "TimeSelectionBottomSheet");
    }

    private void updateSelectedCard(String window) {
        binding.morningCard.setStrokeWidth(1);
        binding.afternoonCard.setStrokeWidth(1);
        binding.eveningCard.setStrokeWidth(1);

        if ("Morning".equals(window)) {
            binding.morningCard.setStrokeWidth(4);
            binding.morningCard.setStrokeColor(getResources().getColor(R.color.blue, getTheme()));
        } else if ("Afternoon".equals(window)) {
            binding.afternoonCard.setStrokeWidth(4);
            binding.afternoonCard.setStrokeColor(getResources().getColor(R.color.blue, getTheme()));
        } else if ("Evening".equals(window)) {
            binding.eveningCard.setStrokeWidth(4);
            binding.eveningCard.setStrokeColor(getResources().getColor(R.color.blue, getTheme()));
        }
    }
}
