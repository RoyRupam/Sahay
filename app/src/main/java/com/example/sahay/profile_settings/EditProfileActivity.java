package com.example.sahay.profile_settings;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ActivityEditProfileBinding;
import com.example.sahay.models.CloudinaryResponse;
import com.example.sahay.models.UserAddress;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.LocationHelper;
import com.example.sahay.utils.RetrofitClient;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EditProfileActivity extends AppCompatActivity {

    private ActivityEditProfileBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private Uri imageUri;
    private String userType;
    private String currentImageUrl;
    private LocationHelper locationHelper;
    private double latitude;
    private double longitude;
    private LoadingDialog loader;

    private final ActivityResultLauncher<String> mGetContent = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    imageUri = uri;
                    binding.profileImage.setImageURI(uri);
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityEditProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        locationHelper = new LocationHelper(this);
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        fetchUserTypeAndDetails();

        binding.backArrow.setOnClickListener(v -> finish());
        binding.cancelButton.setOnClickListener(v -> finish());
        binding.editImageFab.setOnClickListener(v -> mGetContent.launch("image/*"));

        binding.locationIcon.setOnClickListener(view -> {
            locationHelper.requestLocation(new LocationHelper.LocationCallback() {
                @Override
                public void onLocationFetched(double lat, double lng, String fullAddress, String city, String state, String pincode) {
                    binding.addressLineInput.setText(fullAddress);
                    binding.cityInput.setText(city);
                    binding.stateInput.setText(state);
                    binding.pincodeInput.setText(pincode);
                    latitude = lat;
                    longitude = lng;
                }

                @Override
                public void onFailure(String message) {
                    Toast.makeText(EditProfileActivity.this, message, Toast.LENGTH_SHORT).show();
                }
            });
        });

        binding.saveButton.setOnClickListener(v -> {
            if (validateInputs()) {
                if (imageUri != null) {
                    uploadImageToCloudinary();
                } else {
                    saveChanges(currentImageUrl);
                }
            }
        });
    }

    private void fetchUserTypeAndDetails() {
        String uid = mAuth.getUid();
        if (uid == null) {
            Toast.makeText(this, "Session expired", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        loader.show();
        db.collection("users").document(uid).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userType = documentSnapshot.getString("userType");
                        fetchProfileDetails(uid);
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void fetchProfileDetails(String uid) {
        String collection = "customer".equals(userType) ? "customers" : "helpers";
        db.collection(collection).document(uid).get()
                .addOnSuccessListener(doc -> {
                    loader.dismiss();
                    if (doc.exists()) {
                        binding.fullNameInput.setText(doc.getString("name"));
                        binding.phoneNumberInput.setText(doc.getString("phone"));
                        binding.emailInput.setText(doc.getString("email"));
                        Map<String, Object> addressMap = (Map<String, Object>) doc.get("address");
                        if (addressMap != null) {
                            binding.addressLineInput.setText((String) addressMap.get("addressLine"));
                            binding.cityInput.setText((String) addressMap.get("city"));
                            binding.stateInput.setText((String) addressMap.get("state"));
                            binding.pincodeInput.setText((String) addressMap.get("pincode"));
                        }
                        GeoPoint geoPoint = doc.getGeoPoint("location");
                        if (geoPoint != null) {
                            latitude = geoPoint.getLatitude();
                            longitude = geoPoint.getLongitude();
                        }
                        currentImageUrl = doc.getString("profileImage");
                        Glide.with(this)
                                .load(currentImageUrl)
                                .placeholder(R.drawable.profile_placeholder)
                                .into(binding.profileImage);
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private boolean validateInputs() {
        if (binding.fullNameInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Name cannot be empty", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (binding.phoneNumberInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Phone cannot be empty", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void uploadImageToCloudinary() {
        loader.show();
        binding.saveButton.setEnabled(false);
        binding.saveButton.setText("Uploading Image...");

        try {
            InputStream inputStream = getContentResolver().openInputStream(imageUri);
            byte[] buffer = new byte[8192];
            int bytesRead;
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
            byte[] imageBytes = outputStream.toByteArray();
            inputStream.close();

            RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageBytes);
            MultipartBody.Part body = MultipartBody.Part.createFormData("file", "profile_image", requestFile);
            RequestBody preset = RequestBody.create(MediaType.parse("text/plain"), "ImageStorage");
            String uniqueId = UUID.randomUUID().toString();
            RequestBody publicId = RequestBody.create(MediaType.parse("text/plain"), "sahay/" + userType + "s/" + uniqueId);

            RetrofitClient.getCloudinaryService().uploadImage(body, preset, publicId)
                    .enqueue(new Callback<CloudinaryResponse>() {
                        @Override
                        public void onResponse(@NonNull Call<CloudinaryResponse> call, @NonNull Response<CloudinaryResponse> response) {
                            if (response.isSuccessful() && response.body() != null) {
                                saveChanges(response.body().getSecure_url());
                            } else {
                                resetSaveButton();
                                Toast.makeText(EditProfileActivity.this, "Upload failed: " + response.code(), Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onFailure(@NonNull Call<CloudinaryResponse> call, @NonNull Throwable t) {
                            resetSaveButton();
                            Toast.makeText(EditProfileActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });

        } catch (Exception e) {
            resetSaveButton();
            Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void resetSaveButton() {
        loader.dismiss();
        binding.saveButton.setEnabled(true);
        binding.saveButton.setText("Save Changes");
    }

    private void saveChanges(String imageUrl) {
        loader.show();
        binding.saveButton.setEnabled(false);
        binding.saveButton.setText("Saving...");

        String addressLine = binding.addressLineInput.getText().toString().trim();
        String city = binding.cityInput.getText().toString().trim();
        String state = binding.stateInput.getText().toString().trim();
        String pincode = binding.pincodeInput.getText().toString().trim();

        UserAddress address = new UserAddress(addressLine, city, state, pincode);

        locationHelper.resolveLocation(latitude, longitude, addressLine, city, state, pincode, new LocationHelper.GeocodeCallback() {
            @Override
            public void onSuccess(GeoPoint geoPoint) {
                String collection = "customer".equals(userType) ? "customers" : "helpers";
                
                Map<String, Object> updates = new HashMap<>();
                updates.put("name", binding.fullNameInput.getText().toString().trim());
                updates.put("phone", binding.phoneNumberInput.getText().toString().trim());
                updates.put("email", binding.emailInput.getText().toString().trim());
                updates.put("address", address);
                updates.put("location", geoPoint);
                updates.put("profileImage", imageUrl);

                db.collection(collection).document(mAuth.getUid())
                        .update(updates)
                        .addOnSuccessListener(aVoid -> {
                            loader.dismiss();
                            Toast.makeText(EditProfileActivity.this, "Profile updated", Toast.LENGTH_SHORT).show();
                            finish();
                        })
                        .addOnFailureListener(e -> {
                            resetSaveButton();
                            Toast.makeText(EditProfileActivity.this, "Update failed", Toast.LENGTH_SHORT).show();
                        });
            }

            @Override
            public void onFailure(String message) {
                resetSaveButton();
                Toast.makeText(EditProfileActivity.this, "Geocoding failed: " + message, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        locationHelper.onPermissionResult(requestCode, grantResults);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        locationHelper.onActivityResult(requestCode, resultCode);
    }
}
