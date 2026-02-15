package com.example.sahay.customer;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.ChooseServiceAdapter;
import com.example.sahay.databinding.ActivityChooseServiceBinding;
import com.example.sahay.models.ChooseServiceModel;

import java.util.ArrayList;
import java.util.List;

public class ChooseServiceActivity extends AppCompatActivity {
    private ActivityChooseServiceBinding binding;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);

        binding = ActivityChooseServiceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.servicesRecyclerView.setLayoutManager(new GridLayoutManager(this, 2));

        List<ChooseServiceModel> services = new ArrayList<>();
        services.add(new ChooseServiceModel("Deep Cleaning", "Intensive restoration for your entire home.", R.drawable.ic_launcher_background));
        services.add(new ChooseServiceModel("Daily Cooking", "Fresh meals prepared daily by expert cooks.", R.drawable.ic_launcher_background));
        services.add(new ChooseServiceModel("Pet Care", "Walking, feeding and grooming for your pets.", R.drawable.ic_launcher_background));
        services.add(new ChooseServiceModel("Laundry", "Wash, dry, and fold with premium care.", R.drawable.ic_launcher_background));
        services.add(new ChooseServiceModel("Gardening", "Lawn mowing, pruning and seasonal care.", R.drawable.ic_launcher_background));
        services.add(new ChooseServiceModel("Car Wash", "Detailing and exterior washing at your doorstep.", R.drawable.ic_launcher_background));

        ChooseServiceAdapter adapter = new ChooseServiceAdapter(services);
        binding.servicesRecyclerView.setAdapter(adapter);

        binding.proceedButton.setOnClickListener(v -> {
            startActivity(new Intent(ChooseServiceActivity.this, ScheduleBookingActivity.class));
        });
    }
}