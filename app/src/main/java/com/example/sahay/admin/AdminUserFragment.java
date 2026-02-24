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

import com.example.sahay.adapters.UserAdapter;
import com.example.sahay.customer.CustomerProfileActivity;
import com.example.sahay.databinding.FragmentAdminUserBinding;
import com.example.sahay.helper.HelperProfileActivity;
import com.example.sahay.models.User;

import java.util.ArrayList;
import java.util.List;

public class AdminUserFragment extends Fragment implements UserAdapter.OnUserClickListener {

    private FragmentAdminUserBinding binding;
    List<User> userList = new ArrayList<>();
    UserAdapter adapter;
    private String currentTab = "CUSTOMER";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        binding = FragmentAdminUserBinding.inflate(inflater, container, false);

        binding.tabCustomer.setSelected(true);

        binding.tabCustomer.setOnClickListener(v -> selectTab(binding.tabCustomer));
        binding.tabHelper.setOnClickListener(v -> selectTab(binding.tabHelper));

        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        binding.usersRecyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        userList.add(new User("Arjun Sharma", "+91 98765 43210"));
        userList.add(new User("Priya Kapoor", "+91 87654 32109"));
        userList.add(new User("Rahul Verma", "+91 76543 21098"));
        userList.add(new User("Sonia Nair", "+91 95432 10987"));
        userList.add(new User("Manish Kumar", "+91 91234 56789"));
        userList.add(new User("Ishita Das", "+91 88888 77777"));

        adapter = new UserAdapter(userList, this);
        binding.usersRecyclerView.setAdapter(adapter);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void selectTab(TextView selected) {

        binding.tabCustomer.setSelected(false);
        binding.tabHelper.setSelected(false);

        selected.setSelected(true);

        if (selected == binding.tabCustomer) {
            currentTab = "CUSTOMER";
            binding.recentUsersTitle.setText("RECENT CUSTOMERS");
        } else if (selected == binding.tabHelper) {
            currentTab = "HELPER";
            binding.recentUsersTitle.setText("RECENT HELPERS");
        }

    }

    @Override
    public void onUserClick(int position) {
        Intent intent;
        if (currentTab.equals("CUSTOMER")) {
            intent = new Intent(getActivity(), CustomerProfileActivity.class);
        } else {
            intent = new Intent(getActivity(), HelperProfileActivity.class);
        }
        startActivity(intent);
    }
}
