package com.example.sahay.auth;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityCustomerRegistrationBinding;
import com.example.sahay.utils.LocationHelper;


public class CustomerRegistrationActivity extends AppCompatActivity {
    private LocationHelper locationHelper;
    ActivityCustomerRegistrationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCustomerRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.createAccountButton.setOnClickListener(view -> {
            startActivity(new Intent(CustomerRegistrationActivity.this, CustomerDashboardActivity.class));
            finish();
        });

        binding.loginLink.setOnClickListener(view -> {
            startActivity(new Intent(CustomerRegistrationActivity.this, LoginActivity.class));
            finish();
        });

        locationHelper = new LocationHelper(this);

        binding.locationIcon.setOnClickListener(view -> {

            locationHelper.requestLocation(new LocationHelper.LocationCallback() {

                @Override
                public void onLocationFetched(double lat, double lng,
                                              String fullAddress,
                                              String city,
                                              String state,
                                              String pincode) {

                    binding.addressLineInput.setText(fullAddress);
                    binding.cityInput.setText(city);
                    binding.stateInput.setText(state);
                    binding.pincodeInput.setText(pincode);
                }

                @Override
                public void onFailure(String message) {
                    binding.addressLineInput.setError(message);
                }
            });
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode,
                                           @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {

        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        locationHelper.onPermissionResult(requestCode, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode,
                                    int resultCode,
                                    Intent data) {

        super.onActivityResult(requestCode, resultCode, data);

        locationHelper.onActivityResult(requestCode, resultCode);
    }
}