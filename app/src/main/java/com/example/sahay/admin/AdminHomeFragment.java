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

import com.example.sahay.adapters.QueueAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.databinding.FragmentAdminHomeBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.UserStatus;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment implements QueueAdapter.OnQueueActionListener {

    private FragmentAdminHomeBinding binding;
    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;
    
    private QueueAdapter queueAdapter;
    private List<HelperModel> pendingHelpersList;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList, false, service -> {
            // Handle service click
        });
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        pendingHelpersList = new ArrayList<>();
        queueAdapter = new QueueAdapter(pendingHelpersList, this);
        binding.verificationQueueRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.verificationQueueRecyclerView.setAdapter(queueAdapter);

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        fetchPendingHelpers();
        fetchServicesFromFirestore();
    }

    private void fetchPendingHelpers() {
        db.collection("helpers")
                .whereEqualTo("status", UserStatus.PENDING.getValue())
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        pendingHelpersList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            HelperModel helper = document.toObject(HelperModel.class);
                            pendingHelpersList.add(helper);
                        }
                        queueAdapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error getting helpers: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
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
    public void onAccept(HelperModel helper) {
        updateHelperStatus(helper, UserStatus.APPROVED.getValue());
    }

    @Override
    public void onDecline(HelperModel helper) {
        updateHelperStatus(helper, UserStatus.REJECTED.getValue());
    }

    private void updateHelperStatus(HelperModel helper, String newStatus) {
        db.collection("helpers").document(helper.getHelperId())
                .update("status", newStatus)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(getContext(), "Helper " + newStatus, Toast.LENGTH_SHORT).show();
                    fetchPendingHelpers(); // Refresh the list
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to update status: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
