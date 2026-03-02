package com.example.sahay.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.booking.BookingDetailActivity;
import com.example.sahay.databinding.ItemPendingRequestBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.ServiceModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class PendingRequestAdapter extends RecyclerView.Adapter<PendingRequestAdapter.ViewHolder> {

    private final List<BookingModel> bookings;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private int expandedPosition = -1;

    public PendingRequestAdapter(List<BookingModel> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPendingRequestBinding binding = ItemPendingRequestBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        final int currentPosition = holder.getAdapterPosition();
        
        // Expansion Logic
        boolean isExpanded = currentPosition == expandedPosition;
        holder.binding.buttonsLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> {
            expandedPosition = isExpanded ? -1 : currentPosition;
            notifyDataSetChanged();
        });

        // 1. Timing from booking table
        if (booking.getStartTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("EEEE, hh:mm a", Locale.getDefault());
            holder.binding.bookingTime.setText(sdf.format(booking.getStartTime().toDate()));
        }

        // 2. Fetch service name and icon using serviceId (Foreign Key)
        db.collection("services").document(booking.getServiceId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    ServiceModel service = documentSnapshot.toObject(ServiceModel.class);
                    if (service != null) {
                        holder.binding.serviceTitle.setText(service.getName());
                        Glide.with(holder.itemView.getContext())
                                .load(service.getImage())
                                .placeholder(R.drawable.profile_placeholder)
                                .into(holder.binding.serviceIcon);
                    }
                });

        // 3. Fetch customer location/addressLine using customerId (Foreign Key)
        db.collection("customers").document(booking.getCustomerId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    CustomerModel customer = documentSnapshot.toObject(CustomerModel.class);
                    if (customer != null && customer.getAddress() != null) {
                        holder.binding.bookingLocation.setText(customer.getAddress().getAddressLine());
                    }
                });

        // 4. Handle buttons
        holder.binding.acceptButton.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), BookingDetailActivity.class);
            intent.putExtra("bookingId", booking.getBookingId());
            v.getContext().startActivity(intent);
        });

        holder.binding.declineButton.setOnClickListener(v -> {
            Context context = v.getContext();
            SharedPreferences prefs = context.getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
            Set<String> rejectedIds = new HashSet<>(prefs.getStringSet("rejected_booking_ids", new HashSet<>()));
            rejectedIds.add(booking.getBookingId());
            prefs.edit().putStringSet("rejected_booking_ids", rejectedIds).apply();
            
            // Remove from list and notify
            bookings.remove(currentPosition);
            notifyItemRemoved(currentPosition);
            notifyItemRangeChanged(currentPosition, bookings.size());
        });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemPendingRequestBinding binding;

        public ViewHolder(ItemPendingRequestBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
