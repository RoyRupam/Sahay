package com.example.sahay.customer;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ActivityCustomerProfileBinding;
import com.example.sahay.models.CustomerModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.Locale;

public class CustomerProfileActivity extends AppCompatActivity {

    private ActivityCustomerProfileBinding binding;
    private FirebaseFirestore db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityCustomerProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        db = FirebaseFirestore.getInstance();

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String customerId = getIntent().getStringExtra("customerId");
        if (customerId != null && !customerId.isEmpty()) {
            fetchCustomerDetails(customerId);
        } else {
            Toast.makeText(this, "Customer ID missing", Toast.LENGTH_SHORT).show();
            finish();
        }

        binding.backArrow.setOnClickListener(v -> finish());
    }

    private void fetchCustomerDetails(String customerId) {
        db.collection("customers").document(customerId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        CustomerModel customer = documentSnapshot.toObject(CustomerModel.class);
                        if (customer != null) {
                            populateUi(customer);
                        }
                    } else {
                        Toast.makeText(this, "Customer not found", Toast.LENGTH_SHORT).show();
                    }
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void populateUi(CustomerModel customer) {
        binding.customerName.setText(customer.getName());
        
        String joinDate = "Sahay Customer";
        if (customer.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy", Locale.getDefault());
            joinDate = "Joined Sahay in " + sdf.format(customer.getCreatedAt().toDate());
        }
        binding.customerStatus.setText(joinDate);

        Glide.with(this)
                .load(customer.getProfileImage())
                .placeholder(R.drawable.profile_placeholder)
                .into(binding.profileImage);

        binding.phoneNumberText.setText(customer.getPhone());
        binding.emailText.setText(customer.getEmail());
        
        if (customer.getAddress() != null) {
            binding.addressText.setText(customer.getAddress().getAddressLine());
        }
    }
}
