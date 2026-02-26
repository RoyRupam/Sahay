package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.HelperAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentCustomerHomeBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CustomerHomeFragment extends Fragment {

    private FragmentCustomerHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerHomeBinding.inflate(inflater, container, false);

        // Services
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList,false, service -> {
            // Handle service click if needed, e.g., to edit service
            // startActivity(new Intent(requireContext(), ChooseServiceActivity.class)); // Example
        });
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        fetchServicesFromFirestore();

        // Helpers
        binding.helpersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        List<HelperModel> helpers = new ArrayList<>();
        helpers.add(new HelperModel("Sita Devi", "Expert Cook & Cleaning", R.drawable.ic_launcher_background));
        helpers.add(new HelperModel("Anjali K.", "Certified Nanny", R.drawable.ic_launcher_background));
        HelperAdapter helperAdapter = new HelperAdapter(helpers);
        binding.helpersRecyclerView.setAdapter(helperAdapter);

        return binding.getRoot();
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
                        serviceAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error getting services: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}
