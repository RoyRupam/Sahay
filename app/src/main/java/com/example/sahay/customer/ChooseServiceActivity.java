package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChooseServiceActivity extends AppCompatActivity {
    private ActivityChooseServiceBinding binding;
    private FirebaseFirestore db;
    private ChooseServiceAdapter chooseServiceAdapter;
    private List<ServiceModel> servicesList;
    private String serviceId = null;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityChooseServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        serviceId = getIntent().getStringExtra("serviceId");
        boolean isSearch = getIntent().getBooleanExtra("isSearch", false);

        if(isSearch) {
            binding.searchBar.requestFocus();
        }

        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();

        chooseServiceAdapter = new ChooseServiceAdapter(servicesList, false, service -> {
            // Update bottom panel when a service is selected
            binding.bottomBar.setVisibility(View.VISIBLE);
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

        setupSearchBar();
    }

    private void setupSearchBar() {
        binding.searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterServices(s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    private void filterServices(String query) {
        List<ServiceModel> filteredList = new ArrayList<>();
        if (query.isEmpty()) {
            filteredList.addAll(servicesList);
        } else {
            for (ServiceModel service : servicesList) {
                if (service.getName().toLowerCase().contains(query.toLowerCase())) {
                    filteredList.add(service);
                }
            }
        }
        chooseServiceAdapter.updateList(filteredList);
        binding.bottomBar.setVisibility(View.GONE);
    }

    private void fetchServicesFromFirestore() {
        loader.show();
        db.collection("services")
                .get()
                .addOnCompleteListener(task -> {
                    loader.dismiss();
                    if (task.isSuccessful()) {
                        servicesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            ServiceModel service = document.toObject(ServiceModel.class);
                            servicesList.add(service);
                            if(serviceId != null && serviceId.equals(service.getServiceId())) {
                                chooseServiceAdapter.setSelectedPosition(servicesList.indexOf(service));
                                binding.bottomBar.setVisibility(View.VISIBLE);
                                binding.selectedServicesText.setText(service.getName() + " - ₹" + service.getPrice());
                            }
                        }
                        chooseServiceAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(this, "Error getting services: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
