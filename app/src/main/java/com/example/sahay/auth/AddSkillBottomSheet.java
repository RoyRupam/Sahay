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
import androidx.recyclerview.widget.GridLayoutManager;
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
    private final List<ServiceModel> allServicesList = new ArrayList<>();
    private final List<ServiceModel> filteredList = new ArrayList<>();
    private final List<String> alreadySelectedIds = new ArrayList<>();

    private FirebaseFirestore db;
    private ServiceAdapter serviceAdapter;
    private OnSkillsSelectedListener listener;

    public interface OnSkillsSelectedListener {
        void onSkillsSelected(List<ServiceModel> selectedSkills);
    }

    public void setOnSkillsSelectedListener(OnSkillsSelectedListener listener) {
        this.listener = listener;
    }

    public void setAlreadySelectedSkills(List<ServiceModel> selectedSkills) {
        this.alreadySelectedIds.clear();
        for (ServiceModel service : selectedSkills) {
            alreadySelectedIds.add(service.getServiceId());
        }
    }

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

        serviceAdapter = new ServiceAdapter(filteredList, true, null);
        recyclerView.setLayoutManager(new GridLayoutManager(getContext(), 3));
        recyclerView.setAdapter(serviceAdapter);

        fetchServicesFromFirestore();

        setupSearch();

        addButton.setOnClickListener(v -> {
            if (listener != null) {
                listener.onSkillsSelected(serviceAdapter.getSelectedServices());
            }
            dismiss();
        });

        return view;
    }

    private void fetchServicesFromFirestore() {
        db.collection("services")
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        allServicesList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            ServiceModel service = document.toObject(ServiceModel.class);
                            // Only add if not already selected
                            if (!alreadySelectedIds.contains(service.getServiceId())) {
                                allServicesList.add(service);
                            }
                        }
                        updateFilteredList("");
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
                updateFilteredList(s.toString());
            }

            @Override public void afterTextChanged(Editable s) {}
        });
    }

    private void updateFilteredList(String query) {
        filteredList.clear();
        if (query.isEmpty()) {
            filteredList.addAll(allServicesList);
        } else {
            String lowerQuery = query.toLowerCase();
            for (ServiceModel service : allServicesList) {
                if (service.getName() != null && service.getName().toLowerCase().contains(lowerQuery)) {
                    filteredList.add(service);
                }
            }
        }
        serviceAdapter.notifyDataSetChanged();
    }
}