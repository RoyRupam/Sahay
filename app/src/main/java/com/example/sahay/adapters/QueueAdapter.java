package com.example.sahay.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ItemVerificationQueueBinding;
import com.example.sahay.models.HelperModel;
import com.example.sahay.helper.HelperProfileActivity;

import java.util.List;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    private final List<HelperModel> helpers;
    private final OnQueueActionListener listener;

    public interface OnQueueActionListener {
        void onAccept(HelperModel helper);
        void onDecline(HelperModel helper);
    }

    public QueueAdapter(List<HelperModel> helpers, OnQueueActionListener listener) {
        this.helpers = helpers;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemVerificationQueueBinding binding = ItemVerificationQueueBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HelperModel helper = helpers.get(position);
        holder.binding.helperName.setText(helper.getName());
        
        if (helper.getJobDetails() != null) {
            String specialty = (helper.getJobDetails().getWorkType() != null && !helper.getJobDetails().getWorkType().isEmpty()) 
                ? helper.getJobDetails().getWorkType().get(0) : "General";
            holder.binding.helperSpecialty.setText(specialty + " • ");
            holder.binding.helperExperience.setText(helper.getJobDetails().getExperience() + " years exp");
        }

        Glide.with(holder.itemView.getContext())
                .load(helper.getProfileImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.binding.helperImage);
        
        holder.binding.acceptButton.setOnClickListener(v -> listener.onAccept(helper));
        holder.binding.declineButton.setOnClickListener(v -> listener.onDecline(helper));

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), HelperProfileActivity.class);
            intent.putExtra("helperId", helper.getHelperId());
            intent.putExtra("userType", "admin");
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return helpers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemVerificationQueueBinding binding;

        public ViewHolder(ItemVerificationQueueBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
