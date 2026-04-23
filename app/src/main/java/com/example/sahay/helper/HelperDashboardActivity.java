package com.example.sahay.helper;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.sahay.R;
import com.example.sahay.chat.ChatFragment;
import com.example.sahay.booking.BookingFragment;
import com.example.sahay.customer.CustomerHomeFragment;
import com.example.sahay.customer.CustomerProfileFragment;
import com.example.sahay.databinding.ActivityHelperDashboardBinding;

public class HelperDashboardActivity extends AppCompatActivity {
    ActivityHelperDashboardBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityHelperDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(binding.getRoot(), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);

            Insets imeInsets = insets.getInsets(WindowInsetsCompat.Type.ime());
            boolean isKeyboardVisible = imeInsets.bottom > 0;

            binding.bottomNav.setVisibility(isKeyboardVisible ? View.GONE : View.VISIBLE);

            int bottomSpace = 0;
            if (isKeyboardVisible) {
                bottomSpace = imeInsets.bottom;
            }

            binding.fragmentContainer.setPadding(0, 0, 0, bottomSpace);

            return insets;
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_home)
                selectedFragment = new HelperHomeFragment();
            else if (item.getItemId() == R.id.nav_bookings)
                selectedFragment = new BookingFragment();
            else if (item.getItemId() == R.id.nav_chat)
                selectedFragment = new ChatFragment();
            else if (item.getItemId() == R.id.nav_profile)
                selectedFragment = new HelperProfileFragment();

            loadFragment(selectedFragment);
            return true;
        });

        handleNavigationIntent(getIntent());

        if (savedInstanceState == null
                && !getIntent().getBooleanExtra("startChatFragment", false)
                && !getIntent().getBooleanExtra("startBookingFragment", false)) {

            loadFragment(new HelperHomeFragment()); // Assuming default is HelperHomeFragment
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }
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

    private void loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }

    public void switchToBookingFragment() {
        binding.bottomNav.setSelectedItemId(R.id.nav_bookings);
    }
}
