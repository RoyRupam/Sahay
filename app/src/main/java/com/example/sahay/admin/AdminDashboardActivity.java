package com.example.sahay.admin;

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
import com.example.sahay.customer.CustomerHomeFragment;
import com.example.sahay.customer.CustomerProfileFragment;
import com.example.sahay.databinding.ActivityAdminDashboardBinding;

public class AdminDashboardActivity extends AppCompatActivity {
    ActivityAdminDashboardBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityAdminDashboardBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.bottomNav.setOnItemSelectedListener(item -> {
            Fragment selectedFragment = null;

            if (item.getItemId() == R.id.nav_home)
                selectedFragment = new CustomerHomeFragment();
            else if (item.getItemId() == R.id.nav_users)
                selectedFragment = new BookingFragment();
            else if (item.getItemId() == R.id.nav_bookings)
                selectedFragment = new ChatFragment();
            else if (item.getItemId() == R.id.nav_settings)
                selectedFragment = new CustomerProfileFragment();

            loadFragment(selectedFragment);
            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new CustomerHomeFragment());
            binding.bottomNav.setSelectedItemId(R.id.nav_home);
        }
    }

    private void loadFragment(Fragment fragment) {
        if (fragment != null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, fragment)
                    .commit();
        }
    }
}