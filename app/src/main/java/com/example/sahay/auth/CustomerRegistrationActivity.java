package com.example.sahay.auth;

import android.content.Intent;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.sahay.R;
import com.example.sahay.customer.CustomerDashboardActivity;
import com.example.sahay.databinding.ActivityCustomerRegistrationBinding;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.UserAddress;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.LocationHelper;
import com.example.sahay.utils.RegistrationValidation;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.GeoPoint;

import java.util.HashMap;
import java.util.Map;


public class CustomerRegistrationActivity extends AppCompatActivity {
    private LocationHelper locationHelper;
    private double latitude;
    private double longitude;
    private LoadingDialog loader;

    ActivityCustomerRegistrationBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityCustomerRegistrationBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.loginLink.setOnClickListener(view -> {
            startActivity(new Intent(CustomerRegistrationActivity.this, LoginActivity.class));
            finishAffinity();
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

        binding.confirmPasswordVisibility.setOnClickListener(v -> {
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

        binding.createAccountButton.setOnClickListener(view -> {
            String name = binding.fullNameInput.getText().toString();
            String phone = binding.phoneNumberInput.getText().toString();
            String email = binding.emailInput.getText().toString();
            String password = binding.passwordInput.getText().toString();
            String cpassword = binding.confirmPasswordInput.getText().toString();
            String pincode = binding.pincodeInput.getText().toString();

            if(!RegistrationValidation.isValidName(name)) {
                binding.fullNameInput.setError("Invalid name");
                return;
            }

            if(!RegistrationValidation.isValidPhone(phone)) {
                binding.phoneNumberInput.setError("Invalid phone");
                return;
            }

            if(!RegistrationValidation.isValidEmail(email)) {
                binding.emailInput.setError("Invalid email");
                return;
            }

            if(!RegistrationValidation.isValidPassword(password)) {
                binding.passwordInput.setError("Weak password");
                return;
            } else if (!cpassword.equals(password)) {
                binding.confirmPasswordInput.setError("Passwords do not match");
                return;
            }

            if(!RegistrationValidation.isValidAddress(
                    binding.addressLineInput.getText().toString(),
                    binding.cityInput.getText().toString(),
                    binding.stateInput.getText().toString())) {
                binding.addressLineInput.setError("Invalid address");
                return;
            }

            if(!RegistrationValidation.isValidPincode(pincode)) {
                binding.pincodeInput.setError("Invalid pincode");
                return;
            }

            if(!binding.termsCheckbox.isChecked()) {
                Toast.makeText(this, "Please accept terms and conditions", Toast.LENGTH_SHORT).show();
                return;
            }

            loader.show();
            FirebaseAuth mAuth = FirebaseAuth.getInstance();

            mAuth.createUserWithEmailAndPassword(email, password)
                    .addOnCompleteListener(task -> {

                        if(task.isSuccessful()) {

                            String uid = mAuth.getCurrentUser().getUid();

                            saveCustomer(uid,name,phone,email);

                        } else {
                            loader.dismiss();
                            Toast.makeText(this,
                                    task.getException().getMessage(),
                                    Toast.LENGTH_SHORT).show();
                        }
                    });
        });
    }

    private void saveCustomer(String uid, String name, String phone, String email) {

        String addressLine = binding.addressLineInput.getText().toString();
        String city = binding.cityInput.getText().toString();
        String state = binding.stateInput.getText().toString();
        String pincode = binding.pincodeInput.getText().toString();

        UserAddress address = new UserAddress(
                addressLine,
                city,
                state,
                pincode
        );

        locationHelper.resolveLocation(
                latitude,
                longitude,
                addressLine,
                city,
                state,
                pincode,
                new LocationHelper.GeocodeCallback() {

                    @Override
                    public void onSuccess(GeoPoint geoPoint) {
                        createCustomerInFirestore(uid, name, phone, email, address, geoPoint);
                    }

                    @Override
                    public void onFailure(String message) {
                        loader.dismiss();
                        Toast.makeText(CustomerRegistrationActivity.this, message, Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void createCustomerInFirestore(String uid,
                                           String name,
                                           String phone,
                                           String email,
                                           UserAddress address,
                                           GeoPoint geoPoint) {

        FirebaseFirestore db = FirebaseFirestore.getInstance();

        Map<String, Object> userMap = new HashMap<>();
        userMap.put("uid", uid);
        userMap.put("userType", "customer");
        userMap.put("createdAt", Timestamp.now());

        db.collection("users").document(uid).set(userMap);

        CustomerModel customer = new CustomerModel(
                uid,
                name,
                phone,
                email,
                "",
                address,
                geoPoint,
                UserStatus.ACTIVE.getValue(),
                null
        );

        db.collection("customers")
                .document(uid)
                .set(customer)
                .addOnSuccessListener(unused -> {
                    loader.dismiss();
                    startActivity(new Intent(
                            CustomerRegistrationActivity.this,
                            CustomerDashboardActivity.class));
                    finishAffinity();
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    FirebaseAuth.getInstance()
                            .getCurrentUser()
                            .delete();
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
