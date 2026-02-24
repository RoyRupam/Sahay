package com.example.sahay.adapters;

import android.content.Intent;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.R;
import com.example.sahay.booking.BookingDetailActivity;
import com.example.sahay.databinding.ItemBookingCardBinding;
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
        ItemBookingCardBinding binding = ItemBookingCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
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

        boolean isExpanded = booking.isExpanded();
        holder.binding.expandableLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            booking.setExpanded(!isExpanded);
            notifyItemChanged(position);
        });

        holder.binding.viewDetailsButton.setOnClickListener(v -> {
            holder.itemView.getContext().startActivity(new Intent(holder.itemView.getContext(), BookingDetailActivity.class));
        });

        holder.binding.cancelButton.setOnClickListener(v -> {
            // Handle cancel button click
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemBookingCardBinding binding;

        public ViewHolder(ItemBookingCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
