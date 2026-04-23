package com.example.sahay.admin;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import android.text.Editable;
import android.text.TextWatcher;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import com.example.sahay.adapters.UserAdapter;
import com.example.sahay.customer.CustomerProfileActivity;
import com.example.sahay.databinding.FragmentAdminUserBinding;
import com.example.sahay.helper.HelperProfileActivity;
import com.example.sahay.models.User;
import com.example.sahay.utils.LoadingDialog;
import com.example.sahay.utils.UserStatus;
import com.google.android.material.chip.Chip;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminUserFragment extends Fragment implements UserAdapter.OnUserClickListener {

    private FragmentAdminUserBinding binding;
    private FirebaseFirestore db;
    private List<User> userList = new ArrayList<>();
    private List<User> filteredList = new ArrayList<>();
    private UserAdapter adapter;
    private String currentTab = "CUSTOMER";
    private String currentStatusFilter = null;
    private String currentSearchQuery = "";
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminUserBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(requireContext());

        binding.tabCustomer.setSelected(true);

        binding.tabCustomer.setOnClickListener(v -> selectTab(binding.tabCustomer));
        binding.tabHelper.setOnClickListener(v -> selectTab(binding.tabHelper));

        binding.filterButton.setOnClickListener(v -> {
            if (binding.filterOptionsScrollView.getVisibility() == View.VISIBLE) {
                binding.filterOptionsScrollView.setVisibility(View.GONE);
            } else {
                binding.filterOptionsScrollView.setVisibility(View.VISIBLE);
            }
        });

        binding.statusActive.setOnClickListener(v -> filterUsers("active", null));
        binding.statusApproved.setOnClickListener(v -> filterUsers("approved", null));
        binding.statusPending.setOnClickListener(v -> filterUsers("pending", null));
        binding.statusRejected.setOnClickListener(v -> filterUsers("rejected", null));
        binding.statusBlocked.setOnClickListener(v -> filterUsers("blocked", null));

        setupSearchBar();

        return binding.getRoot();
    }

    private void setupSearchBar() {
        binding.searchBar.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterUsers(null, s.toString());
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserAdapter(filteredList, this);
        binding.usersRecyclerView.setAdapter(adapter);

        updateChipVisibility();
        fetchUsers();
    }

    private void fetchUsers() {
        loader.show();
        String collection = currentTab.equals("CUSTOMER") ? "customers" : "helpers";
        db.collection(collection)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (loader != null) loader.dismiss();
                    if (binding == null) return;
                    if (task.isSuccessful()) {
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String id = document.getId();
                            String name = document.getString("name");
                            String phone = document.getString("phone");
                            String status = document.getString("status");

                            User user = new User(id, name, phone, status);
                            userList.add(user);
                        }
                        filterUsers(currentStatusFilter, currentSearchQuery);
                    } else {
                        Toast.makeText(getContext(), "Error: " + task.getException().getMessage(),
                                Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void filterUsers(String statusFilter, String searchQuery) {
        if (userList == null) return;

        if (statusFilter != null) {
            currentStatusFilter = statusFilter;
            updateChipSelectionUI(statusFilter);
        }

        if (searchQuery != null) {
            currentSearchQuery = searchQuery.toLowerCase().trim();
        }

        filteredList.clear();

        for (User user : userList) {
            boolean matchesStatus = isMatchesStatus(user);

            boolean matchesSearch = true;
            if (!currentSearchQuery.isEmpty()) {
                String name = user.getName() != null ? user.getName().toLowerCase() : "";
                String phone = user.getPhone() != null ? user.getPhone().toLowerCase() : "";
                matchesSearch = name.contains(currentSearchQuery) || phone.contains(currentSearchQuery);
            }

            if (matchesStatus && matchesSearch) {
                filteredList.add(user);
            }
        }

        binding.recentUsersTitle.setText("RECENT " + currentTab + "S (" + filteredList.size() + ")");
        adapter.notifyDataSetChanged();
    }

    private boolean isMatchesStatus(User user) {
        boolean matchesStatus = false;
        if (currentStatusFilter == null) {
            // Default logic
            if (user.getStatus().equals(UserStatus.ACTIVE.getValue()) ||
                    user.getStatus().equals(UserStatus.APPROVED.getValue())) {
                matchesStatus = true;
            }
        } else {
            if (user.getStatus().equalsIgnoreCase(currentStatusFilter)) {
                matchesStatus = true;
            }
        }
        return matchesStatus;
    }

    private void updateChipSelectionUI(String statusFilter) {
        switch (statusFilter.toLowerCase()) {
            case "active":
                binding.statusActive.setChecked(true);
                handleChipSelectionColor(binding.statusActive.getId());
                break;
            case "approved":
                binding.statusApproved.setChecked(true);
                handleChipSelectionColor(binding.statusApproved.getId());
                break;
            case "pending":
                binding.statusPending.setChecked(true);
                handleChipSelectionColor(binding.statusPending.getId());
                break;
            case "rejected":
                binding.statusRejected.setChecked(true);
                handleChipSelectionColor(binding.statusRejected.getId());
                break;
            case "blocked":
                binding.statusBlocked.setChecked(true);
                handleChipSelectionColor(binding.statusBlocked.getId());
                break;
        }
    }

    private void selectTab(TextView selected) {
        if (selected.isSelected()) return;

        binding.tabCustomer.setSelected(false);
        binding.tabHelper.setSelected(false);

        selected.setSelected(true);

        if (selected == binding.tabCustomer) {
            currentTab = "CUSTOMER";
            currentStatusFilter = "active";
        } else {
            currentTab = "HELPER";
            currentStatusFilter = "approved";
        }

        binding.searchBar.setText(""); // Clear search on tab switch
        currentSearchQuery = "";

        updateChipVisibility();
        fetchUsers();
    }

    private void updateChipVisibility() {
        if (currentTab.equals("CUSTOMER")) {
            binding.statusActive.setVisibility(View.VISIBLE);
            binding.statusBlocked.setVisibility(View.VISIBLE);
            
            binding.statusApproved.setVisibility(View.GONE);
            binding.statusPending.setVisibility(View.GONE);
            binding.statusRejected.setVisibility(View.GONE);
            
            binding.statusActive.setChecked(true);
            handleChipSelectionColor(binding.statusActive.getId());
        } else {
            binding.statusApproved.setVisibility(View.VISIBLE);
            binding.statusPending.setVisibility(View.VISIBLE);
            binding.statusRejected.setVisibility(View.VISIBLE);
            binding.statusBlocked.setVisibility(View.VISIBLE);
            
            binding.statusActive.setVisibility(View.GONE);
            
            binding.statusApproved.setChecked(true);
            handleChipSelectionColor(binding.statusApproved.getId());
        }
    }

    private void handleChipSelectionColor(int checkedId) {
        int[] chipIds = {
                binding.statusActive.getId(),
                binding.statusApproved.getId(),
                binding.statusPending.getId(),
                binding.statusRejected.getId(),
                binding.statusBlocked.getId()
        };
        Log.d("Chip Selected", "Called");

        for (int id : chipIds) {
            Chip chip = binding.getRoot().findViewById(id);
            if (chip == null) continue;
            
            if (id == checkedId) {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.parseColor("#007AFF")));
                chip.setTextColor(Color.WHITE);
                chip.setChipStrokeWidth(0);
            } else {
                chip.setChipBackgroundColor(ColorStateList.valueOf(Color.TRANSPARENT));
                chip.setTextColor(Color.BLACK);
                chip.setChipStrokeColor(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
                chip.setChipStrokeWidth(1f);
            }
        }
    }

    @Override
    public void onUserClick(int position) {
        User user = filteredList.get(position);
        Intent intent;
        if (currentTab.equals("CUSTOMER")) {
            intent = new Intent(getActivity(), CustomerProfileActivity.class);
            intent.putExtra("customerId", user.getUserId());
        } else {
            intent = new Intent(getActivity(), HelperProfileActivity.class);
            intent.putExtra("helperId", user.getUserId());
            intent.putExtra("userType", "admin");
        }
        startActivity(intent);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
