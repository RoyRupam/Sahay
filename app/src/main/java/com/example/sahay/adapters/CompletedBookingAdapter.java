package com.example.sahay.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.booking.BookingDetailActivity;
import com.example.sahay.databinding.ItemCompletedBookingBinding;
import com.example.sahay.models.CompletedBooking;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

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
        CompletedBooking booking = completedBookings.get(position);
        holder.binding.serviceName.setText(booking.getServiceName());
        holder.binding.servicePrice.setText(booking.getPrice());
        holder.binding.helperName.setText(booking.getHelperName());
        holder.binding.customerName.setText(booking.getCustomerName());

        if (booking.getCompletionDate() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.getDefault());
            holder.binding.completionDate.setText(sdf.format(booking.getCompletionDate().toDate()));
        }

        Glide.with(holder.itemView.getContext())
                .load(booking.getHelperImage())
                .placeholder(R.drawable.profile_placeholder)
                .into(holder.binding.helperImage);

        Glide.with(holder.itemView.getContext())
                .load(booking.getCustomerImage())
                .placeholder(R.drawable.profile_placeholder)
                .into(holder.binding.customerImage);

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BookingDetailActivity.class);
            intent.putExtra("bookingId", booking.getBookingId());
            v.getContext().startActivity(intent);
        });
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
