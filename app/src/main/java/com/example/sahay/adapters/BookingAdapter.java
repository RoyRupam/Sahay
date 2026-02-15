package com.example.sahay.adapters;

import android.graphics.Color;
import android.transition.TransitionManager;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.R;
import com.example.sahay.databinding.ItemBookingRequestedBinding;
import com.example.sahay.models.Booking;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private final List<Booking> bookings;

    public BookingAdapter(List<Booking> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingRequestedBinding binding = ItemBookingRequestedBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Booking booking = bookings.get(position);
        holder.binding.bookingTitle.setText(booking.getTitle());
        holder.binding.bookingDate.setText(booking.getDate());
        holder.binding.bookingTime.setText(booking.getTime());
        holder.binding.statusText.setText(booking.getStatus());

        if (booking.getStatus().equals("PENDING")) {
            holder.binding.statusText.setBackgroundResource(R.drawable.status_pending_bg);
            holder.binding.statusText.setTextColor(Color.parseColor("#B45309"));
        }
        else if (booking.getStatus().equals("CONFIRMED")) {
            holder.binding.statusText.setBackgroundResource(R.drawable.status_confirmed_bg);
            holder.binding.statusText.setTextColor(Color.parseColor("#1D4ED8"));
        }
        else if (booking.getStatus().equals("COMPLETED")) {
            holder.binding.statusText.setBackgroundResource(R.drawable.status_completed_bg);
            holder.binding.statusText.setTextColor(Color.parseColor("#047857"));
        }


        holder.itemView.setOnClickListener(v -> {
            boolean isExpanded = booking.isExpanded();
            booking.setExpanded(!isExpanded);

            TransitionManager.beginDelayedTransition(holder.binding.cardView);

            holder.binding.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookingRequestedBinding binding;

        public ViewHolder(ItemBookingRequestedBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
