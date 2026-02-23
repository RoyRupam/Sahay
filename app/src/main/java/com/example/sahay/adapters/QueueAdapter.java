package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemVerificationQueueBinding;
import com.example.sahay.models.HelperModel;

import java.util.List;

public class QueueAdapter extends RecyclerView.Adapter<QueueAdapter.ViewHolder> {

    private final List<HelperModel> helpers;

    public QueueAdapter(List<HelperModel> helpers) {
        this.helpers = helpers;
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
        holder.binding.helperSpecialty.setText(helper.getSpecialty() + " • ");
        holder.binding.helperExperience.setText(helper.getExperience());
        holder.binding.helperImage.setImageResource(helper.getImage());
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
