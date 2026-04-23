package com.example.sahay.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.databinding.ItemChooseServiceBinding;
import com.example.sahay.models.ServiceModel;

import java.util.ArrayList;
import java.util.List;

public class ChooseServiceAdapter extends RecyclerView.Adapter<ChooseServiceAdapter.ViewHolder> {

    private List<ServiceModel> services;
    private boolean isAdminMode;
    private OnServiceClickListener listener;
    private int selectedPosition = -1;

    public interface OnServiceClickListener {
        void onServiceClick(ServiceModel service);
    }

    public ChooseServiceAdapter(List<ServiceModel> services,
                                boolean isAdminMode,
                                OnServiceClickListener listener) {
        this.services = services;
        this.isAdminMode = isAdminMode;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemChooseServiceBinding binding = ItemChooseServiceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ServiceModel service = services.get(position);
        holder.binding.serviceTitle.setText(service.getName());
        holder.binding.serviceDescription.setText(service.getDescription());

        Glide.with(holder.itemView.getContext())
                .load(service.getImage())
                .into(holder.binding.serviceIcon);

        // Highlight selection
        if (!isAdminMode) {
            if (selectedPosition == position) {
                holder.binding.getRoot().setStrokeColor(Color.parseColor("#007AFF"));
                holder.binding.getRoot().setStrokeWidth(4);
            } else {
                holder.binding.getRoot().setStrokeColor(Color.TRANSPARENT);
                holder.binding.getRoot().setStrokeWidth(1);
            }
        }

        holder.itemView.setOnClickListener(v -> {
            if (isAdminMode) {
                listener.onServiceClick(service);
            } else {
                int previousSelected = selectedPosition;
                selectedPosition = holder.getAdapterPosition();
                notifyItemChanged(previousSelected);
                notifyItemChanged(selectedPosition);
                listener.onServiceClick(service);
            }
        });
    }

    @Override
    public int getItemCount() {
        return services.size();
    }

    public void updateList(List<ServiceModel> newList) {
        this.services = newList;
        this.selectedPosition = -1;
        notifyDataSetChanged();
    }

    public ServiceModel getSelectedService() {
        if (selectedPosition != -1 && selectedPosition < services.size()) {
            return services.get(selectedPosition);
        }
        return null;
    }

    public void setSelectedPosition(int position) {
        selectedPosition = position;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemChooseServiceBinding binding;

        public ViewHolder(ItemChooseServiceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
