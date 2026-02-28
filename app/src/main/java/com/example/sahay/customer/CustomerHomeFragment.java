package com.example.sahay.customer;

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

import com.example.sahay.adapters.HelperAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentCustomerHomeBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CustomerHomeFragment extends Fragment {

    private FragmentCustomerHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;
    private HelperAdapter helperAdapter;
    private List<HelperModel> helpersList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();

        // Services setup
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList, false, service -> {
            // Handle service click
        });
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        // Helpers setup
        helpersList = new ArrayList<>();
        helperAdapter = new HelperAdapter(helpersList);
        binding.helpersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.helpersRecyclerView.setAdapter(helperAdapter);

        fetchServicesFromFirestore();
        fetchHelpersFromFirestore();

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

    private void fetchHelpersFromFirestore() {
        db.collection("helpers")
                .whereEqualTo("status", UserStatus.APPROVED.getValue())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        helpersList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            HelperModel helper = document.toObject(HelperModel.class);
                            helpersList.add(helper);
                        }
                        helperAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error getting helpers: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
