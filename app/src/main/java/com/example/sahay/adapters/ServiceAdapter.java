package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ItemServiceBinding;
import com.example.sahay.models.ServiceModel;

import java.util.ArrayList;
import java.util.List;

public class ServiceAdapter extends RecyclerView.Adapter<ServiceAdapter.ViewHolder> {

    private final List<ServiceModel> services;
    private final boolean selectionMode;
    private final OnServiceClickListener listener;

    private final List<ServiceModel> selectedServices = new ArrayList<>();

    public interface OnServiceClickListener {
        void onServiceClick(ServiceModel service);
    }

    public ServiceAdapter(List<ServiceModel> services,
                          boolean selectionMode,
                          OnServiceClickListener listener) {
        this.services = services;
        this.selectionMode = selectionMode;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemServiceBinding binding = ItemServiceBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        ServiceModel service = services.get(position);

        holder.binding.serviceName.setText(service.getName());

        Glide.with(holder.itemView.getContext())
                .load(service.getImage())
                .into(holder.binding.serviceIcon);

        if (selectionMode) {

            if (selectedServices.contains(service)) {
                holder.binding.getRoot().setBackgroundResource(R.drawable.bg_service_selected);
            } else {
                holder.binding.getRoot().setBackgroundResource(R.drawable.edit_text_background);
            }

            holder.binding.getRoot().setOnClickListener(v -> {

                if (selectedServices.contains(service)) {
                    selectedServices.remove(service);
                } else {
                    selectedServices.add(service);
                }

                notifyItemChanged(position);
            });

        } else {

            holder.binding.getRoot().setOnClickListener(v -> {
                if (listener != null) {
                    listener.onServiceClick(service);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    public List<ServiceModel> getSelectedServices() {
        return selectedServices;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ItemServiceBinding binding;

        public ViewHolder(ItemServiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}