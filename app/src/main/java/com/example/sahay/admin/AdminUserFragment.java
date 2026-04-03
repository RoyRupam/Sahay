package com.example.sahay.admin;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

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
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class AdminUserFragment extends Fragment implements UserAdapter.OnUserClickListener {

    private FragmentAdminUserBinding binding;
    private FirebaseFirestore db;
    private List<User> userList = new ArrayList<>();
    private UserAdapter adapter;
    private String currentTab = "CUSTOMER";

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentAdminUserBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();

        binding.tabCustomer.setSelected(true);

        binding.tabCustomer.setOnClickListener(v -> selectTab(binding.tabCustomer));
        binding.tabHelper.setOnClickListener(v -> selectTab(binding.tabHelper));

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        adapter = new UserAdapter(userList, this);
        binding.usersRecyclerView.setAdapter(adapter);

        fetchUsers();
    }

    private void fetchUsers() {
        String collection = currentTab.equals("CUSTOMER") ? "customers" : "helpers";
        
        db.collection(collection)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnCompleteListener(task -> {
                    if (binding == null) return;
                    if (task.isSuccessful()) {
                        userList.clear();
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            String id = document.getId();
                            String name = document.getString("name");
                            String phone = document.getString("phone");
                            
                            // Map Firestore document to User model
                            User user = new User(id, name, phone);
                            userList.add(user);
                        }
                        adapter.notifyDataSetChanged();
                    } else {
                        Toast.makeText(getContext(), "Error: " + task.getException().getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void selectTab(TextView selected) {
        if (selected.isSelected()) return;

        binding.tabCustomer.setSelected(false);
        binding.tabHelper.setSelected(false);

        selected.setSelected(true);

        if (selected == binding.tabCustomer) {
            currentTab = "CUSTOMER";
            binding.recentUsersTitle.setText("RECENT CUSTOMERS");
        } else {
            currentTab = "HELPER";
            binding.recentUsersTitle.setText("RECENT HELPERS");
        }
        
        fetchUsers();
    }

    @Override
    public void onUserClick(int position) {
        User user = userList.get(position);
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
