package com.example.sahay.auth;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.R;
import com.example.sahay.adapters.ServiceAdapter;
import com.example.sahay.models.ServiceModel;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AddSkillBottomSheet extends BottomSheetDialogFragment {

    private RecyclerView recyclerView;
    private EditText searchEditText;
    private Button addButton;

    private ServiceAdapter adapter;
    private List<ServiceModel> serviceList = new ArrayList<>();
    private List<ServiceModel> filteredList = new ArrayList<>();

    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private List<ServiceModel> servicesList;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottom_sheet_add_skill, container, false);

        recyclerView = view.findViewById(R.id.skill_recycler);
        searchEditText = view.findViewById(R.id.search_skill);
        addButton = view.findViewById(R.id.btn_add_skill);

        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();
        serviceAdapter = new ServiceAdapter(servicesList,false, service -> {
            // Handle service click if needed, e.g., to edit service
            // startActivity(new Intent(requireContext(), ChooseServiceActivity.class)); // Example
        });

        fetchServicesFromFirestore();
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