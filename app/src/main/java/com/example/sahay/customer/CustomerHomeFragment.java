package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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

import java.util.ArrayList;
import java.util.List;

public class CustomerHomeFragment extends Fragment {

    private FragmentCustomerHomeBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCustomerHomeBinding.inflate(inflater, container, false);

        // Services
        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        List<ServiceModel> services = new ArrayList<>();
        services.add(new ServiceModel("Cleaning", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Cooking", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Childcare", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Elderly", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("Pet Care", R.drawable.ic_launcher_background));
        services.add(new ServiceModel("More", R.drawable.ic_launcher_background));
        ServiceAdapter serviceAdapter = new ServiceAdapter(services,false, service -> {
            startActivity(new Intent(requireContext(), ChooseServiceActivity.class));
        });
        binding.servicesRecyclerView.setAdapter(serviceAdapter);

        // Helpers
        binding.helpersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        List<HelperModel> helpers = new ArrayList<>();
        helpers.add(new HelperModel("Sita Devi", "Expert Cook & Cleaning", R.drawable.ic_launcher_background));
        helpers.add(new HelperModel("Anjali K.", "Certified Nanny", R.drawable.ic_launcher_background));
        HelperAdapter helperAdapter = new HelperAdapter(helpers);
        binding.helpersRecyclerView.setAdapter(helperAdapter);

        return binding.getRoot();
    }
}
