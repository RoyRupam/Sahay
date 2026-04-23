package com.example.sahay.helper;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.databinding.ActivityOtpverificationBinding;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FieldValue;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class OTPVerificationActivity extends AppCompatActivity {
    private ActivityOtpverificationBinding binding;
    private FirebaseFirestore db;
    private Long enteredOtp;
    private int attemptCount = 0;
    private static final int MAX_ATTEMPTS = 3;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityOtpverificationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        loader = new LoadingDialog(this);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        db = FirebaseFirestore.getInstance();
        String bookingId = getIntent().getStringExtra("bookingId");
        String customerPhone = getIntent().getStringExtra("customerPhone");
        binding.otpDescription.setText("We've sent a 4-digit code to +91 " + customerPhone);

        generateAndSendOtp(bookingId, customerPhone);

        binding.verifyProceedButton.setOnClickListener(v -> {
            if(binding.otpDigit1.getText().toString().isEmpty() ||
                    binding.otpDigit2.getText().toString().isEmpty() ||
                    binding.otpDigit3.getText().toString().isEmpty() ||
                    binding.otpDigit4.getText().toString().isEmpty()) {
                Toast.makeText(this, "Please enter the OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            enteredOtp = Long.parseLong(binding.otpDigit1.getText().toString() +
                    binding.otpDigit2.getText().toString() +
                    binding.otpDigit3.getText().toString() +
                    binding.otpDigit4.getText().toString());

            verifyAndProceed(bookingId, enteredOtp);
        });

        binding.resendCodeButton.setOnClickListener(v -> {
            generateAndSendOtp(bookingId, customerPhone);
        });

        binding.backArrow.setOnClickListener(v -> setStatusToActive(bookingId));

        getOnBackPressedDispatcher().addCallback(this,
                new OnBackPressedCallback(true) {
                    @Override
                    public void handleOnBackPressed() {
                        setStatusToActive(bookingId);
                    }
                });
    }

    private void generateAndSendOtp(String bookingId, String customerPhone) {
        loader.show();
        int otp = 1000 + new Random().nextInt(9000);

        Map<String, Object> otpData = new HashMap<>();
        otpData.put("otp", otp);
        otpData.put("verified", false);
        otpData.put("generatedAt", Timestamp.now());

        db.collection("otpVerification")
                .document(bookingId)
                .set(otpData)
                .addOnSuccessListener(aVoid -> {
                    db.collection("bookings")
                            .document(bookingId)
                            .update("status", BookingStatus.COMPLETION_REQUESTED.getValue())
                            .addOnCompleteListener(task -> loader.dismiss());
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Failed to generate OTP", Toast.LENGTH_SHORT).show();
                });
    }

    private void verifyAndProceed(String bookingId, Long enteredOtp) {
        loader.show();
        db.collection("otpVerification")
                .document(bookingId)
                .get()
                .addOnSuccessListener(doc -> {
                    Long storedOtp = doc.getLong("otp");
                    if (storedOtp != null && storedOtp.equals(enteredOtp)) {

                        db.collection("bookings").document(bookingId).get()
                                .addOnSuccessListener(bookingDoc -> {
                            String helperId = bookingDoc.getString("helperId");
                            if (helperId != null) {
                                db.collection("helpers").document(helperId)
                                        .update("jobDetails.jobsCompleted", FieldValue.increment(1));
                            }
                        });
                        
                        db.collection("bookings")
                                .document(bookingId)
                                .update("status", BookingStatus.COMPLETED.getValue());

                        db.collection("otpVerification")
                                .document(bookingId)
                                .update("verified", true)
                                .addOnSuccessListener(aVoid -> {
                                    loader.dismiss();
                                    Toast.makeText(this, "Booking Completed Successfully",
                                            Toast.LENGTH_SHORT).show();
                                    startActivity(new Intent(this, BookingCompletedActivity.class));
                                    finish();
                                })
                                .addOnFailureListener(e -> loader.dismiss());
                    } else {
                        loader.dismiss();
                        attemptCount++;
                        if (attemptCount >= MAX_ATTEMPTS) {
                            Toast.makeText(this, "Maximum attempts reached. Booking reset to active.",
                                    Toast.LENGTH_LONG).show();
                            setStatusToActive(bookingId);
                        } else {
                            Toast.makeText(this, "Wrong OTP. " + (MAX_ATTEMPTS - attemptCount) + " attempts left.",
                                    Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    public void setStatusToActive(String bookingId) {
        loader.show();
        db.collection("bookings")
                .document(bookingId)
                .update("status", BookingStatus.ACTIVE.getValue())
                .addOnSuccessListener(aVoid -> {
                    loader.dismiss();
                    finish();
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    finish();
                });
    }
}
