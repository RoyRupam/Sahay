package com.example.sahay.adapters;

import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ItemTodayScheduleBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.CustomerModel;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.utils.BookingStatus;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class TodayScheduleAdapter extends RecyclerView.Adapter<TodayScheduleAdapter.ViewHolder> {

    private final List<BookingModel> bookings;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();
    private int expandedPosition = -1;

    public TodayScheduleAdapter(List<BookingModel> bookings) {
        this.bookings = bookings;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodayScheduleBinding binding = ItemTodayScheduleBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BookingModel booking = bookings.get(position);
        final int currentPosition = holder.getAdapterPosition();

        // Expandable Logic
        boolean isExpanded = currentPosition == expandedPosition;
        holder.binding.actionButtonsLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.itemView.setOnClickListener(v -> {
            expandedPosition = isExpanded ? -1 : currentPosition;
            notifyDataSetChanged();
        });

        // Status Tag
        holder.binding.activeTag.setVisibility(booking.getStatus().equals(BookingStatus.ACTIVE.getValue()) ? View.VISIBLE : View.GONE);
        if (booking.getStatus().equals(BookingStatus.CONFIRMED.getValue())) {
            holder.binding.activeTag.setVisibility(View.VISIBLE);
            holder.binding.activeTag.setText("Confirmed");
            holder.binding.activeTag.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.green));
        } else {
            holder.binding.activeTag.setText("Active");
            holder.binding.activeTag.setTextColor(holder.itemView.getContext().getResources().getColor(R.color.blue));
        }

        // Time Slot
        if (booking.getStartTime() != null && booking.getEndTime() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String timeSlot = sdf.format(booking.getStartTime().toDate()) + " - " + sdf.format(booking.getEndTime().toDate());
            holder.binding.serviceTimeSlot.setText(timeSlot);
        }

        // Fetch Service Details (Icon)
        db.collection("services").document(booking.getServiceId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    ServiceModel service = documentSnapshot.toObject(ServiceModel.class);
                    if (service != null) {
                        Glide.with(holder.itemView.getContext())
                                .load(service.getImage())
                                .placeholder(R.drawable.profile_placeholder)
                                .into(holder.binding.serviceIconTimeline);
                    }
                });

        // Fetch Customer Details (Name & Location)
        db.collection("customers").document(booking.getCustomerId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    CustomerModel customer = documentSnapshot.toObject(CustomerModel.class);
                    if (customer != null) {
                        db.collection("services").document(booking.getServiceId()).get()
                                .addOnSuccessListener(sDoc -> {
                                    String sName = sDoc.getString("name");
                                    holder.binding.serviceTitle.setText(sName + " - " + customer.getName());
                                });
                        
                        if (customer.getAddress() != null) {
                            holder.binding.serviceLocation.setText(customer.getAddress().getAddressLine());
                        }

                        // Call Button
                        holder.binding.callButton.setOnClickListener(v -> {
                            Intent intent = new Intent(Intent.ACTION_DIAL);
                            intent.setData(Uri.parse("tel:" + customer.getPhone()));
                            v.getContext().startActivity(intent);
                        });

                        // Map Button
                        holder.binding.mapButton.setOnClickListener(v -> {
                            if (customer.getLocation() != null) {
                                String uri = String.format(Locale.ENGLISH, "geo:%f,%f?q=%f,%f(%s)", 
                                        customer.getLocation().getLatitude(), customer.getLocation().getLongitude(),
                                        customer.getLocation().getLatitude(), customer.getLocation().getLongitude(), customer.getName());
                                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(uri));
                                intent.setPackage("com.google.android.apps.maps");
                                v.getContext().startActivity(intent);
                            }
                        });
                    }
                });
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemTodayScheduleBinding binding;

        public ViewHolder(ItemTodayScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
