package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemHelperBinding;
import com.example.sahay.models.HelperModel;

import java.util.List;

public class HelperAdapter extends RecyclerView.Adapter<HelperAdapter.ViewHolder> {

    private final List<HelperModel> helpers;

    public HelperAdapter(List<HelperModel> helpers) {
        this.helpers = helpers;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemHelperBinding binding = ItemHelperBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        HelperModel helper = helpers.get(position);
        holder.binding.helperName.setText(helper.getName());
        holder.binding.helperSpecialty.setText(helper.getSpecialty());
        holder.binding.helperRating.setText(String.valueOf(helper.getRating()));
        holder.binding.helperImage.setImageResource(helper.getImage());
    }

    @Override
    public int getItemCount() {
        return helpers.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemHelperBinding binding;

        public ViewHolder(ItemHelperBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
