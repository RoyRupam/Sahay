package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemCompletedBookingBinding;
import com.example.sahay.models.CompletedBooking;

import java.util.List;

public class CompletedBookingAdapter extends RecyclerView.Adapter<CompletedBookingAdapter.ViewHolder> {

    private final List<CompletedBooking> completedBookings;

    public CompletedBookingAdapter(List<CompletedBooking> completedBookings) {
        this.completedBookings = completedBookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCompletedBookingBinding binding = ItemCompletedBookingBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CompletedBooking completedBooking = completedBookings.get(position);
        holder.binding.serviceName.setText(completedBooking.getServiceName());
        holder.binding.servicePrice.setText(completedBooking.getPrice());
        holder.binding.helperName.setText(completedBooking.getHelperName());
        holder.binding.customerName.setText(completedBooking.getCustomerName());
        holder.binding.completionDate.setText(completedBooking.getDateTime());
        holder.binding.helperImage.setImageResource(completedBooking.getHelperImage());
        holder.binding.customerImage.setImageResource(completedBooking.getCustomerImage());
    }

    @Override
    public int getItemCount() {
        return completedBookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemCompletedBookingBinding binding;

        public ViewHolder(ItemCompletedBookingBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
