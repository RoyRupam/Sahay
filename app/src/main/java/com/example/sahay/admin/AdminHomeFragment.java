package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.example.sahay.R;
import com.example.sahay.adapters.QueueAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.customer.ChooseServiceActivity;
import com.example.sahay.databinding.FragmentAdminHomeBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment {

    private FragmentAdminHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList,false, service -> {
            // Handle service click if needed, e.g., to edit service
            // startActivity(new Intent(requireContext(), ChooseServiceActivity.class)); // Example
        });
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        populateVerificationQueue();
        fetchServicesFromFirestore(); // Fetch services from Firestore
    }

    private void populateVerificationQueue() {
        binding.verificationQueueRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        List<HelperModel> helpers = new ArrayList<>();
        helpers.add(new HelperModel("Sunita Devi", "Cook", R.drawable.ic_launcher_background, "5 years exp"));
        helpers.add(new HelperModel("Lakshmi P.", "Nanny", R.drawable.ic_launcher_background, "3 years exp"));
        QueueAdapter queueAdapter = new QueueAdapter(helpers);
        binding.verificationQueueRecyclerView.setAdapter(queueAdapter);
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

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
