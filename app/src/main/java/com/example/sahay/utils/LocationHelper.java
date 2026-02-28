package com.example.sahay.utils;

import android.Manifest;
import android.app.Activity;
import android.content.IntentSender;
import android.content.pm.PackageManager;
import android.location.Address;
import android.location.Geocoder;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.android.gms.common.api.ResolvableApiException;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.LocationSettingsRequest;
import com.google.android.gms.location.Priority;
import com.google.android.gms.location.SettingsClient;
import com.google.firebase.firestore.GeoPoint;

import java.io.IOException;
import java.util.List;
import java.util.Locale;

public class LocationHelper {

    private final Activity activity;
    private final FusedLocationProviderClient fusedLocationClient;
    private LocationCallback pendingCallback;
    private static LocationHelper currentInstance;

    public interface LocationCallback {
        void onLocationFetched(double lat, double lng,
                               String fullAddress,
                               String city,
                               String state,
                               String pincode);

        void onFailure(String message);
    }

    public interface GeocodeCallback {
        void onSuccess(GeoPoint geoPoint);
        void onFailure(String message);
    }

    public LocationHelper(Activity activity) {
        this.activity = activity;
        fusedLocationClient =
                LocationServices.getFusedLocationProviderClient(activity);
        currentInstance = this;
    }

    // 🔥 MAIN METHOD (Call this from Activity/Fragment)
    public void requestLocation(LocationCallback callback) {

        this.pendingCallback = callback;

        if (ContextCompat.checkSelfPermission(activity,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {

            ActivityCompat.requestPermissions(activity,
                    new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                    101);
            return;
        }

        checkLocationSettings();
    }

    private void checkLocationSettings() {

        LocationRequest locationRequest =
                new LocationRequest.Builder(
                        Priority.PRIORITY_HIGH_ACCURACY, 10000)
                        .build();

        LocationSettingsRequest.Builder builder =
                new LocationSettingsRequest.Builder()
                        .addLocationRequest(locationRequest);

        SettingsClient client =
                LocationServices.getSettingsClient(activity);

        client.checkLocationSettings(builder.build())
                .addOnSuccessListener(response ->
                        fetchLastLocation(pendingCallback))
                .addOnFailureListener(e -> {

                    if (e instanceof ResolvableApiException) {
                        try {
                            ((ResolvableApiException) e)
                                    .startResolutionForResult(activity, 102);
                        } catch (IntentSender.SendIntentException ex) {
                            pendingCallback.onFailure("GPS error");
                        }
                    } else {
                        pendingCallback.onFailure("Enable GPS");
                    }
                });
    }

    private void fetchLastLocation(LocationCallback callback) {

        if (ActivityCompat.checkSelfPermission(activity,
                Manifest.permission.ACCESS_FINE_LOCATION)
                != PackageManager.PERMISSION_GRANTED) {
            callback.onFailure("Permission not granted");
            return;
        }

        fusedLocationClient.getCurrentLocation(
                Priority.PRIORITY_HIGH_ACCURACY,
                null
        ).addOnSuccessListener(location -> {

            if (location != null) {

                double lat = location.getLatitude();
                double lng = location.getLongitude();

                reverseGeocode(lat, lng, callback);

            } else {
                callback.onFailure("Unable to fetch location");
            }
        });
    }

    private void reverseGeocode(double lat,
                                double lng,
                                LocationCallback callback) {

        new Thread(() -> {

            try {

                if (!Geocoder.isPresent()) {
                    callback.onFailure("Geocoder not available");
                    return;
                }

                Geocoder geocoder =
                        new Geocoder(activity, Locale.getDefault());

                List<Address> addresses =
                        geocoder.getFromLocation(lat, lng, 1);

                if (addresses == null || addresses.isEmpty()) {
                    callback.onFailure("Address not found");
                    return;
                }

                Address address = addresses.get(0);

                String fullAddress =
                        address.getAddressLine(0) != null ?
                                address.getAddressLine(0) : "";

                String city =
                        address.getLocality() != null ?
                                address.getLocality() : "";

                String state =
                        address.getAdminArea() != null ?
                                address.getAdminArea() : "";

                String pincode =
                        address.getPostalCode() != null ?
                                address.getPostalCode() : "";

                activity.runOnUiThread(() ->
                        callback.onLocationFetched(
                                lat, lng,
                                fullAddress,
                                city,
                                state,
                                pincode));

            } catch (IOException e) {
                activity.runOnUiThread(() ->
                        callback.onFailure("Geocoding failed"));
            }

        }).start();
    }

    public void onPermissionResult(int requestCode,
                                   int[] grantResults) {

        if (requestCode == 101 &&
                grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            checkLocationSettings();
        }
    }

    public void onActivityResult(int requestCode,
                                 int resultCode) {

        if (requestCode == 102 &&
                resultCode == Activity.RESULT_OK) {

            fetchLastLocation(pendingCallback);
        }
    }

    public static void forwardPermissionResult(int requestCode,
                                               int[] grantResults) {

        if (currentInstance != null) {
            currentInstance.onPermissionResult(requestCode, grantResults);
        }
    }

    public static void forwardActivityResult(int requestCode,
                                             int resultCode) {

        if (currentInstance != null) {
            currentInstance.onActivityResult(requestCode, resultCode);
        }
    }

    // Manual address rendering
    public void resolveLocation(double lat,
                                double lng,
                                String addressLine,
                                String city,
                                String state,
                                String pincode,
                                GeocodeCallback callback) {

        // ✅ If GPS already fetched
        if (lat != 0 || lng != 0) {
            callback.onSuccess(new GeoPoint(lat, lng));
            return;
        }

        // 🔥 Manual entry fallback
        String fullAddress = addressLine + ", "
                + city + ", "
                + state + ", "
                + pincode;

        geocodeAddress(fullAddress, callback);
    }

    private void geocodeAddress(String fullAddress,
                                GeocodeCallback callback) {

        new Thread(() -> {

            try {

                if (!Geocoder.isPresent()) {
                    activity.runOnUiThread(() ->
                            callback.onFailure("Geocoder not available"));
                    return;
                }

                Geocoder geocoder =
                        new Geocoder(activity, Locale.getDefault());

                List<Address> addressList =
                        geocoder.getFromLocationName(fullAddress, 1);

                if (addressList == null || addressList.isEmpty()) {
                    activity.runOnUiThread(() ->
                            callback.onFailure("Invalid address"));
                    return;
                }

                double lat = addressList.get(0).getLatitude();
                double lng = addressList.get(0).getLongitude();

                GeoPoint geoPoint = new GeoPoint(lat, lng);

                activity.runOnUiThread(() ->
                        callback.onSuccess(geoPoint));

            } catch (IOException e) {
                activity.runOnUiThread(() ->
                        callback.onFailure("Geocoding failed"));
            }

        }).start();
    }
}