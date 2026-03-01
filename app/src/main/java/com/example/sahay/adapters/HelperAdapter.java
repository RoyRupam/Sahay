package com.example.sahay.adapters;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ItemHelperBinding;
import com.example.sahay.helper.HelperProfileActivity;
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
        
        if (helper.getJobDetails() != null && helper.getJobDetails().getWorkType() != null && !helper.getJobDetails().getWorkType().isEmpty()) {
            holder.binding.helperSpecialty.setText(helper.getJobDetails().getWorkType().get(0));
        } else {
            holder.binding.helperSpecialty.setText("General");
        }

        if (helper.getJobDetails() != null) {
            holder.binding.helperRating.setText(String.valueOf(helper.getJobDetails().getRatingAverage()));
        }

        Glide.with(holder.itemView.getContext())
                .load(helper.getProfileImage())
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(holder.binding.helperImage);
        
        holder.binding.viewButton.setOnClickListener(v -> {
            Intent intent = new Intent(v.getContext(), HelperProfileActivity.class);
            intent.putExtra("helperId", helper.getHelperId());
            intent.putExtra("userType", "customer");
            v.getContext().startActivity(intent);
        });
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
