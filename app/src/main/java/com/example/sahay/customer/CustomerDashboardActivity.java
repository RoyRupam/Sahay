package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.sahay.R;
import com.example.sahay.booking.BookingFragment;
import com.example.sahay.chat.ChatFragment;
import com.example.sahay.databinding.ActivityCustomerDashboardBinding;

public class CustomerDashboardActivity extends AppCompatActivity {
    ActivityCustomerDashboardBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCustomerDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0);
            return insets;
        });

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

        if(getIntent().getBooleanExtra("startBookingFragment", false)) {
            loadFragment(new BookingFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_bookings);
        } else if (savedInstanceState == null) {
            loadFragment(new CustomerHomeFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }

        binding.fab.setOnClickListener(v -> {
            startActivity(new Intent(CustomerDashboardActivity.this, ChooseServiceActivity.class));
        });
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }
}
