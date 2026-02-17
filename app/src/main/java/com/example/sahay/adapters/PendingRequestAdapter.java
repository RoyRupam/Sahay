package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemPendingRequestBinding;
import com.example.sahay.models.PendingRequest;

import java.util.List;

public class PendingRequestAdapter extends RecyclerView.Adapter<PendingRequestAdapter.ViewHolder> {

    private final List<PendingRequest> pendingRequests;

    public PendingRequestAdapter(List<PendingRequest> pendingRequests) {
        this.pendingRequests = pendingRequests;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPendingRequestBinding binding = ItemPendingRequestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        PendingRequest pendingRequest = pendingRequests.get(position);
        holder.binding.serviceTitle.setText(pendingRequest.getServiceTitle());
        holder.binding.bookingTime.setText(pendingRequest.getTime());
        holder.binding.bookingLocation.setText(pendingRequest.getLocation());
        holder.binding.serviceIcon.setImageResource(pendingRequest.getServiceIcon());
    }

    @Override
    public int getItemCount() {
        return pendingRequests.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPendingRequestBinding binding;

        public ViewHolder(ItemPendingRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
