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

import com.example.sahay.R;
import com.example.sahay.adapters.QueueAdapter;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.customer.ChooseServiceActivity;
import com.example.sahay.databinding.FragmentAdminHomeBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.models.ServiceModel;

import java.util.ArrayList;
import java.util.List;

public class AdminHomeFragment extends Fragment {

    private FragmentAdminHomeBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        populateVerificationQueue();
        populateServices();
    }

    private void populateVerificationQueue() {
        binding.verificationQueueRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        List<HelperModel> helpers = new ArrayList<>();
        helpers.add(new HelperModel("Sunita Devi", "Cook", R.drawable.ic_launcher_background, "5 years exp"));
        helpers.add(new HelperModel("Lakshmi P.", "Nanny", R.drawable.ic_launcher_background, "3 years exp"));
        QueueAdapter queueAdapter = new QueueAdapter(helpers);
        binding.verificationQueueRecyclerView.setAdapter(queueAdapter);
    }

    private void populateServices() {
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        List<ServiceModel> services = new ArrayList<>();
        services.add(new ServiceModel("Cleaning", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Cooking", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Plumbing", R.drawable.ic_launcher_background));
        ServiceAdapter serviceAdapter = new ServiceAdapter(services,false, service -> {
            startActivity(new Intent(requireContext(), ChooseServiceActivity.class));
        });
        binding.servicesRecyclerView.setAdapter(serviceAdapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
