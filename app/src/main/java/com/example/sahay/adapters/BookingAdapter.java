package com.example.sahay.adapters;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.booking.BookingDetailActivity;
import com.example.sahay.databinding.ItemBookingCardBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.BookingStatus;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.ViewHolder> {

    private final List<BookingModel> bookings;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private int expandedPosition = -1;
    private String userRole;
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("EEE, dd MMM", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("hh:mm a", Locale.getDefault());

    public BookingAdapter(List<BookingModel> bookings) {
        this.bookings = bookings;
    }

    public void setUserRole(String userRole) {
        this.userRole = userRole;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemBookingCardBinding binding = ItemBookingCardBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        
        // Fetch Service details using foreign key serviceId
        if (booking.getServiceId() != null) {
            db.collection("services").document(booking.getServiceId())
                    .get()
                    .addOnSuccessListener(documentSnapshot -> {
                        if (documentSnapshot.exists()) {
                            ServiceModel service = documentSnapshot.toObject(ServiceModel.class);
                            if (service != null) {
                                holder.binding.bookingTitle.setText(service.getName());
                                Glide.with(holder.itemView.getContext())
                                        .load(service.getImage())
                                        .placeholder(R.drawable.edit_text_background)
                                        .into(holder.binding.bookingIcon);
                            }
                        }
                    });
        }

        // Format Date and Time
        if (booking.getStartTime() != null) {
            holder.binding.bookingDate.setText(dateFormat.format(booking.getStartTime().toDate()));
            String start = timeFormat.format(booking.getStartTime().toDate());
            String end = timeFormat.format(booking.getEndTime().toDate());
            holder.binding.bookingTime.setText(start + " - " + end);
        }

        // Request time relative (Simplified)
        if (booking.getCreatedAt() != null) {
            long diff = System.currentTimeMillis() - booking.getCreatedAt().toDate().getTime();
            long minutes = diff / (1000 * 60);
            if (minutes < 60) {
                holder.binding.bookingRequestTime.setText("Request sent " + minutes + "m ago");
            } else {
                long hours = minutes / 60;
                holder.binding.bookingRequestTime.setText("Request sent " + hours + "h ago");
            }
        }

        String status = booking.getStatus() != null ? booking.getStatus().toUpperCase() : "PENDING";
        holder.binding.statusText.setText(status);

        switch (status) {
            case "PENDING":
                holder.binding.cancelButton.setVisibility(ViewGroup.VISIBLE);
                holder.binding.statusText.setBackgroundResource(R.drawable.status_pending_bg);
                holder.binding.statusText.setTextColor(Color.parseColor("#B45309"));
                break;
            case "CONFIRMED":
                holder.binding.cancelButton.setVisibility(ViewGroup.GONE);
                holder.binding.statusText.setBackgroundResource(R.drawable.status_confirmed_bg);
                holder.binding.statusText.setTextColor(Color.parseColor("#1D4ED8"));
                break;
            case "COMPLETED":
                holder.binding.cancelButton.setVisibility(ViewGroup.GONE);
                holder.binding.statusText.setBackgroundResource(R.drawable.status_completed_bg);
                holder.binding.statusText.setTextColor(Color.parseColor("#047857"));
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (expandedPosition == currentPos) {
                expandedPosition = -1;
            } else {
                expandedPosition = currentPos;
            }
            notifyDataSetChanged();
        });

        holder.binding.expandableLayout.setVisibility(
                expandedPosition == holder.getAdapterPosition() ? View.VISIBLE : View.GONE
        );

        holder.binding.viewDetailsButton.setOnClickListener(v -> {
            Intent intent = new Intent(holder.itemView.getContext(), BookingDetailActivity.class);
            intent.putExtra("bookingId", booking.getBookingId());
            holder.itemView.getContext().startActivity(intent);
        });

        holder.binding.cancelButton.setOnClickListener(v -> {
            int currentPos = holder.getAdapterPosition();
            if (currentPos == RecyclerView.NO_POSITION) return;

            BookingModel currentBooking = bookings.get(currentPos);
            String bookingId = currentBooking.getBookingId();
            Context context = holder.itemView.getContext();

            if ("customer".equals(userRole)) {
                db.collection("bookings").document(bookingId)
                        .update("status", BookingStatus.CANCELLED.getValue())
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(context, "Booking cancelled", Toast.LENGTH_SHORT).show();
                        })
                        .addOnFailureListener(e -> {
                            Toast.makeText(context, "Failed to cancel: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        });
            } else if ("helper".equals(userRole)) {
                // Store in SharedPreferences
                SharedPreferences prefs = context.getSharedPreferences("SahayPrefs", Context.MODE_PRIVATE);
                Set<String> rejectedIds = new HashSet<>(prefs.getStringSet("rejected_booking_ids", new HashSet<>()));
                rejectedIds.add(bookingId);
                prefs.edit().putStringSet("rejected_booking_ids", rejectedIds).apply();
                Toast.makeText(context, "Booking rejected", Toast.LENGTH_SHORT).show();
            }

            // Common logic: Remove from list and update UI
            bookings.remove(currentPos);
            notifyItemRemoved(currentPos);
            notifyItemRangeChanged(currentPos, bookings.size());

            // Adjust expandedPosition if necessary
            if (expandedPosition == currentPos) {
                expandedPosition = -1;
            } else if (expandedPosition > currentPos) {
                expandedPosition--;
            }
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
