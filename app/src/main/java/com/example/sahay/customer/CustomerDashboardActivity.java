package com.example.sahay.customer;

import android.app.Dialog;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.sahay.R;
import com.example.sahay.booking.BookingFragment;
import com.example.sahay.chat.ChatFragment;
import com.example.sahay.databinding.ActivityCustomerDashboardBinding;
import com.example.sahay.utils.BookingStatus;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;

public class CustomerDashboardActivity extends AppCompatActivity {
    private ListenerRegistration otpListener;
    private boolean isOtpDialogShowing = false;
    ActivityCustomerDashboardBinding binding;
    FirebaseFirestore db;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCustomerDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);

            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean isKeyboardVisible = imeInsets.bottom > 0;

            binding.bottomNav.setVisibility(isKeyboardVisible ? View.GONE : View.VISIBLE);
            binding.fab.setVisibility(isKeyboardVisible ? View.GONE : View.VISIBLE);

            int bottomSpace = 0;
            if (isKeyboardVisible) {
                bottomSpace = imeInsets.bottom;
            }

            binding.fragmentContainer.setPadding(0, 0, 0, bottomSpace);

            return insets;
        });

        db = FirebaseFirestore.getInstance();

        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_home)
                selectedFragment = new CustomerHomeFragment();
            else if (item.getItemId() == R.id.nav_bookings)
                selectedFragment = new BookingFragment();
            else if (item.getItemId() == R.id.nav_chat)
                selectedFragment = new ChatFragment();
            else if (item.getItemId() == R.id.nav_profile)
                selectedFragment = new CustomerProfileFragment();

            loadFragment(selectedFragment);
            return true;
        });

        handleNavigationIntent(getIntent());

        if (savedInstanceState == null
                && !getIntent().getBooleanExtra("startChatFragment", false)
                && !getIntent().getBooleanExtra("startBookingFragment", false)) {

            loadFragment(new CustomerHomeFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }

        binding.fab.setOnClickListener(v -> {
            startActivity(new Intent(CustomerDashboardActivity.this, ChooseServiceActivity.class));
        });

        otpNotification();
    }

    @Override
    protected void onNewIntent(@NonNull Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent); // Important!
        handleNavigationIntent(intent);
    }

    private void handleNavigationIntent(Intent intent) {

        if (intent.getBooleanExtra("startChatFragment", false)) {
            loadFragment(new ChatFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_chat);

        } else if (intent.getBooleanExtra("startBookingFragment", false)) {
            loadFragment(new BookingFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_bookings);
        }
    }

    private void otpNotification() {

        String uid = FirebaseAuth.getInstance().getUid();
        if (uid == null) return;

        otpListener = db.collection("bookings")
                .whereEqualTo("customerId", uid)
                .whereEqualTo("status", BookingStatus.COMPLETION_REQUESTED.getValue())
                .addSnapshotListener((snapshots, error) -> {

                    if (error != null || snapshots == null || snapshots.isEmpty()) {
                        return;
                    }

                    for (DocumentSnapshot doc : snapshots.getDocuments()) {

                        String bookingId = doc.getId();
                        // Fetch OTP from otpVerification collection
                        db.collection("otpVerification").document(bookingId).get()
                                .addOnSuccessListener(otpDoc -> {
                                    if (otpDoc.exists()) {
                                        Long otp = otpDoc.getLong("otp");
                                        if (otp != null) {
                                            showOtpDialog(String.valueOf(otp));
                                        }
                                    }
                                });
                    }
                });
    }

    private void showOtpDialog(String otp) {
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(R.layout.dialog_otp_notification);
        dialog.setCancelable(false);

        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            dialog.getWindow().setLayout(
                    WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT
            );
        }

        TextView otpText = dialog.findViewById(R.id.otp_text);
        otpText.setText(otp);

        dialog.findViewById(R.id.close_button).setOnClickListener(v -> {
            dialog.dismiss();
            isOtpDialogShowing = false;
        });

        dialog.setOnDismissListener(d -> isOtpDialogShowing = false);

        dialog.show();
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        if (otpListener != null) {
            otpListener.remove();
        }
    }
}
