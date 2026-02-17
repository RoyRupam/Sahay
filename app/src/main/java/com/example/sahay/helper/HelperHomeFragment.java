package com.example.sahay.helper;

import android.os.Bundle;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.sahay.R;
import com.example.sahay.adapters.PendingRequestAdapter;
import com.example.sahay.adapters.TodayScheduleAdapter;
import com.example.sahay.databinding.FragmentHelperHomeBinding;
import com.example.sahay.models.PendingRequest;
import com.example.sahay.models.TodaySchedule;

import java.util.ArrayList;
import java.util.List;

public class HelperHomeFragment extends Fragment {

    private FragmentHelperHomeBinding binding;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentHelperHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Populate Pending Requests
        populatePendingRequests();

        // Populate Today's Schedule
        populateTodaySchedule();
    }

    private void populatePendingRequests() {
        binding.pendingRequestsRecyclerView.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        List<PendingRequest> pendingRequests = new ArrayList<>();
        pendingRequests.add(new PendingRequest("Deep Cleaning", "Tomorrow, 10:00 AM", "Sector 15, Near City Mall", R.drawable.ic_launcher_background));
        pendingRequests.add(new PendingRequest("Cooking", "Tomorrow, 12:00 PM", "Sector 22, Gurgaon", R.drawable.ic_launcher_background));
        pendingRequests.add(new PendingRequest("Babysitting", "Today, 05:00 PM", "Model Town", R.drawable.ic_launcher_background));
        PendingRequestAdapter pendingRequestAdapter = new PendingRequestAdapter(pendingRequests);
        binding.pendingRequestsRecyclerView.setAdapter(pendingRequestAdapter);
    }

    private void populateTodaySchedule() {
        binding.todayScheduleRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        List<TodaySchedule> todaySchedules = new ArrayList<>();
        todaySchedules.add(new TodaySchedule("Cleaning - Mrs. Sharma", "09:00 AM - 11:00 AM", "Sector 45", "Active", R.drawable.ic_launcher_background, true));
        todaySchedules.add(new TodaySchedule("Cooking - Mr. Verma", "02:00 PM - 04:00 PM", "Green Park", "Inactive", R.drawable.ic_launcher_background, false));
        todaySchedules.add(new TodaySchedule("Babysitting - Mrs. Kaur", "05:00 PM - 07:00 PM", "Model Town", "Inactive", R.drawable.ic_launcher_background, false));
        TodayScheduleAdapter todayScheduleAdapter = new TodayScheduleAdapter(todaySchedules);
        binding.todayScheduleRecyclerView.setAdapter(todayScheduleAdapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
