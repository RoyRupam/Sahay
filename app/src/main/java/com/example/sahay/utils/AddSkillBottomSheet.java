package com.example.sahay.utils;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.R;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.models.ServiceModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import java.util.ArrayList;
import java.util.List;

public class AddSkillBottomSheet extends BottomSheetDialogFragment {

    private RecyclerView recyclerView;
    private EditText searchEditText;
    private Button addButton;

    private ServiceAdapter adapter;
    private List<ServiceModel> serviceList = new ArrayList<>();
    private List<ServiceModel> filteredList = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottom_sheet_add_skill, container, false);

        recyclerView = view.findViewById(R.id.skill_recycler);
        searchEditText = view.findViewById(R.id.search_skill);
        addButton = view.findViewById(R.id.btn_add_skill);

        loadServices();

        filteredList.addAll(serviceList);

        adapter = new ServiceAdapter(filteredList, true, null);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        setupSearch();

        addButton.setOnClickListener(v -> {

            List<ServiceModel> selected = adapter.getSelectedServices();

            // TODO: send back to fragment via interface
            dismiss();
        });

        return view;
    }

    private void loadServices() {
        serviceList.add(new ServiceModel("Cleaning", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Cooking", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Babysitting", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Elder Care", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Pet Care", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Driver", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Gardening", R.drawable.ic_launcher_background));
        serviceList.add(new ServiceModel("Plumbing", R.drawable.ic_launcher_background));
    }

    private void setupSearch() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterList(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void filterList(String text) {
        filteredList.clear();

        for (ServiceModel service : serviceList) {
            if (service.getName().toLowerCase().contains(text.toLowerCase())) {
                filteredList.add(service);
            }
        }

        adapter.notifyDataSetChanged();
    }
}