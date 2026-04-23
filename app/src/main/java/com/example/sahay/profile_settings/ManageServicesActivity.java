package com.example.sahay.profile_settings;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.ChooseServiceAdapter;
import com.example.sahay.profile_settings.AddEditServiceBottomSheet;
import com.example.sahay.databinding.ActivityManageServicesBinding;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ManageServicesActivity extends AppCompatActivity {
    ActivityManageServicesBinding binding;
    private FirebaseFirestore db;
    private ChooseServiceAdapter chooseServiceAdapter;
    private List<ServiceModel> servicesList;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityManageServicesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        loader = new LoadingDialog(this);
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        db = FirebaseFirestore.getInstance();
        servicesList = new ArrayList<>();
        chooseServiceAdapter = new ChooseServiceAdapter(servicesList,true, service -> {
            AddEditServiceBottomSheet sheet = AddEditServiceBottomSheet.newInstance(service);
            sheet.show(getSupportFragmentManager(), "EditMode");
        });
        binding.servicesRecyclerView.setAdapter(chooseServiceAdapter);

        fetchServicesFromFirestore();

        binding.backArrow.setOnClickListener(v -> finish());

        binding.addService.setOnClickListener(v -> {
            AddEditServiceBottomSheet addEditServiceBottomSheet = new AddEditServiceBottomSheet();
            addEditServiceBottomSheet.show(getSupportFragmentManager(), addEditServiceBottomSheet.getTag());
        });

    }

    private void fetchServicesFromFirestore() {
        loader.show();
        db.collection("services")
                .addSnapshotListener((value, error) -> {
                    if (loader != null) {
                        loader.dismiss();
                    }

                    if (value == null) return;

                    servicesList.clear();

                    for (QueryDocumentSnapshot doc : value) {
                        ServiceModel service =
                                doc.toObject(ServiceModel.class);
                        servicesList.add(service);
                    }

                    chooseServiceAdapter.notifyDataSetChanged();
                });
    }
}
