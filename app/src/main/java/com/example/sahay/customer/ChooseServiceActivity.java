package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.ChooseServiceAdapter;
import com.example.sahay.databinding.ActivityChooseServiceBinding;
import com.example.sahay.models.ServiceModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChooseServiceActivity extends AppCompatActivity {
    private ActivityChooseServiceBinding binding;
    private FirebaseFirestore db;
    private ChooseServiceAdapter chooseServiceAdapter;
    private List<ServiceModel> servicesList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityChooseServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();

        chooseServiceAdapter = new ChooseServiceAdapter(servicesList, false, service -> {
            // Update bottom panel when a service is selected
            binding.bottomBar.setVisibility(View.VISIBLE);
            binding.servicesLayout.setBottom(binding.bottomBar.getTop());
            binding.selectedServicesText.setText(service.getName() + " - ₹" + service.getPrice());
        });

        fetchServicesFromFirestore();

        binding.servicesRecyclerView.setAdapter(chooseServiceAdapter);

        binding.proceedButton.setOnClickListener(v -> {
            ServiceModel selectedService = chooseServiceAdapter.getSelectedService();
            if (selectedService != null) {
                Intent intent = new Intent(ChooseServiceActivity.this, ScheduleBookingActivity.class);
                intent.putExtra("serviceId", selectedService.getServiceId());
                intent.putExtra("serviceName", selectedService.getName());
                intent.putExtra("servicePrice", selectedService.getPrice());
                startActivity(intent);
            } else {
                Toast.makeText(this, "Please select a service first", Toast.LENGTH_SHORT).show();
            }
        });

        binding.backArrow.setOnClickListener(v -> finish());
    }

    private void fetchServicesFromFirestore() {
        db.collection("services")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        servicesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            ServiceModel service = document.toObject(ServiceModel.class);
                            servicesList.add(service);
                        }
                        chooseServiceAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Error getting services: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
