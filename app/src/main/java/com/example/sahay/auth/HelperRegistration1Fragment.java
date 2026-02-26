package com.example.sahay.auth;

import android.os.Bundle;

import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.databinding.FragmentHelperRegistration1Binding;
import com.example.sahay.utils.LocationHelper;

public class HelperRegistration1Fragment extends Fragment {

    private FragmentHelperRegistration1Binding binding;
    private LocationHelper locationHelper;
    private double latitude;
    private double longitude;

    @Override
    public View onCreateView(LayoutInflater inflater,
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

        return binding.getRoot();
    }
}