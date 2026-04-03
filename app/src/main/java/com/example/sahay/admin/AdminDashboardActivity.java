package com.example.sahay.admin;

import android.os.Bundle;
import android.view.View;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.sahay.R;
import com.example.sahay.chat.ChatFragment;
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
                selectedFragment = new AdminHomeFragment();
            else if (item.getItemId() == R.id.nav_users)
                selectedFragment = new AdminUserFragment();
            else if (item.getItemId() == R.id.nav_bookings)
                selectedFragment = new AdminBookingFragment();
            else if (item.getItemId() == R.id.nav_settings)
                selectedFragment = new AdminSettingFragment();

            loadFragment(selectedFragment);
            return true;
        });

        if (savedInstanceState == null) {
            loadFragment(new AdminHomeFragment());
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