package com.example.sahay.auth;

import android.graphics.Typeface;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;

import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.databinding.FragmentHelperRegistration1Binding;
import com.example.sahay.models.UserAddress;
import com.example.sahay.utils.LocationHelper;
import com.example.sahay.utils.RegistrationValidation;

import java.util.HashMap;
import java.util.Map;

public class HelperRegistration1Fragment extends Fragment {

    private FragmentHelperRegistration1Binding binding;
    private LocationHelper locationHelper;
    private double latitude;
    private double longitude;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        binding = FragmentHelperRegistration1Binding.inflate(inflater, container, false);

        locationHelper = new LocationHelper(requireActivity());

        binding.locationIcon.setOnClickListener(v -> {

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
                    latitude = lat;
                    longitude = lng;
                }

                @Override
                public void onFailure(String message) {
                    binding.addressLineInput.setError(message);
                }
            });

        });

        binding.passwordVisibility.setOnClickListener(v -> {
            if (binding.passwordInput.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                binding.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.passwordVisibility.setImageResource(R.drawable.ic_lock_open);
            } else {
                binding.passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.passwordVisibility.setImageResource(R.drawable.ic_lock);
            }
            binding.passwordInput.setTypeface(Typeface.SANS_SERIF);
            binding.passwordInput.setSelection(binding.passwordInput.getText().length());
        });

        binding.confirmPasswordInput.setOnClickListener(v -> {
            if (binding.confirmPasswordInput.getInputType() == (InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD)) {
                binding.confirmPasswordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                binding.confirmPasswordVisibility.setImageResource(R.drawable.ic_lock_open);
            } else {
                binding.confirmPasswordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                binding.confirmPasswordVisibility.setImageResource(R.drawable.ic_lock);
            }
            binding.confirmPasswordInput.setTypeface(Typeface.SANS_SERIF);
            binding.confirmPasswordInput.setSelection(binding.confirmPasswordInput.getText().length());
        });

        return binding.getRoot();
    }

    public boolean validateFields() {
        String name = binding.fullNameInput.getText().toString().trim();
        String phone = binding.phoneNumberInput.getText().toString().trim();
        String email = binding.emailInput.getText().toString().trim();
        String addressLine = binding.addressLineInput.getText().toString().trim();
        String city = binding.cityInput.getText().toString().trim();
        String state = binding.stateInput.getText().toString().trim();
        String pincode = binding.pincodeInput.getText().toString().trim();
        String password = binding.passwordInput.getText().toString();
        String confirmPassword = binding.confirmPasswordInput.getText().toString();

        boolean isValid = true;

        if (!RegistrationValidation.isValidName(name)) {
            binding.fullNameInput.setError("Name must be at least 3 characters");
            isValid = false;
        }

        if (!RegistrationValidation.isValidPhone(phone)) {
            binding.phoneNumberInput.setError("Enter a valid 10-digit phone number");
            isValid = false;
        }

        if (!RegistrationValidation.isValidEmail(email)) {
            binding.emailInput.setError("Enter a valid email address");
            isValid = false;
        }

        if (!RegistrationValidation.isValidAddress(addressLine, city, state)) {
            binding.addressLineInput.setError("Please fill all address fields");
            isValid = false;
        }

        if (!RegistrationValidation.isValidPincode(pincode)) {
            binding.pincodeInput.setError("Enter a valid 6-digit pincode");
            isValid = false;
        }

        if (!RegistrationValidation.isValidPassword(password)) {
            binding.passwordInput.setError("Password must be at least 8 characters, include uppercase, lowercase and a digit");
            isValid = false;
        }

        if (!password.equals(confirmPassword)) {
            binding.confirmPasswordInput.setError("Passwords do not match");
            isValid = false;
        }

        return isValid;
    }

    public Map<String, Object> getHelperBasicInfo() {
        Map<String, Object> info = new HashMap<>();
        info.put("name", binding.fullNameInput.getText().toString().trim());
        info.put("phone", binding.phoneNumberInput.getText().toString().trim());
        info.put("email", binding.emailInput.getText().toString().trim());
        info.put("password", binding.passwordInput.getText().toString());
        
        UserAddress address = new UserAddress(
            binding.addressLineInput.getText().toString().trim(),
            binding.cityInput.getText().toString().trim(),
            binding.stateInput.getText().toString().trim(),
            binding.pincodeInput.getText().toString().trim()
        );
        info.put("address", address);
        return info;
    }

    public void resolveLocation(LocationHelper.GeocodeCallback callback) {
        String addressLine = binding.addressLineInput.getText().toString().trim();
        String city = binding.cityInput.getText().toString().trim();
        String state = binding.stateInput.getText().toString().trim();
        String pincode = binding.pincodeInput.getText().toString().trim();

        locationHelper.resolveLocation(
                latitude,
                longitude,
                addressLine,
                city,
                state,
                pincode,
                callback);
    }
}
