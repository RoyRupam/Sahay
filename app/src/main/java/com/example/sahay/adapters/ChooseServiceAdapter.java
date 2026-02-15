package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemChooseServiceBinding;
import com.example.sahay.models.ChooseServiceModel;

import java.util.List;

public class ChooseServiceAdapter extends RecyclerView.Adapter<ChooseServiceAdapter.ViewHolder> {

    private final List<ChooseServiceModel> services;

    public ChooseServiceAdapter(List<ChooseServiceModel> services) {
        this.services = services;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChooseServiceBinding binding = ItemChooseServiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ChooseServiceModel service = services.get(position);
        holder.binding.serviceTitle.setText(service.getTitle());
        holder.binding.serviceDescription.setText(service.getDescription());
        holder.binding.serviceIcon.setImageResource(service.getIcon());
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemChooseServiceBinding binding;

        public ViewHolder(ItemChooseServiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
