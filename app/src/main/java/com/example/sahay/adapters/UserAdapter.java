package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemUserBinding;
import com.example.sahay.models.User;

import java.util.List;

public class UserAdapter extends RecyclerView.Adapter<UserAdapter.ViewHolder> {

    private final List<User> users;
    private final OnUserClickListener onUserClickListener;

    public interface OnUserClickListener {
        void onUserClick(int position);
    }

    public UserAdapter(List<User> users, OnUserClickListener onUserClickListener) {
        this.users = users;
        this.onUserClickListener = onUserClickListener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemUserBinding binding = ItemUserBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding, onUserClickListener);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        User user = users.get(position);
        holder.binding.userName.setText(user.getName());
        holder.binding.userPhone.setText(user.getPhone());
        holder.binding.userInitials.setText(user.getInitials());
    }

    @Override
    public int getItemCount() {
        return users.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {
        private final ItemUserBinding binding;
        private final OnUserClickListener onUserClickListener;

        public ViewHolder(ItemUserBinding binding, OnUserClickListener onUserClickListener) {
            super(binding.getRoot());
            this.binding = binding;
            this.onUserClickListener = onUserClickListener;
            itemView.setOnClickListener(this);
        }

        @Override
        public void onClick(View view) {
            onUserClickListener.onUserClick(getAdapterPosition());
        }
    }
}
