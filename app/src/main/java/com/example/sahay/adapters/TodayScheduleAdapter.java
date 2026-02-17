package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.sahay.databinding.ItemTodayScheduleBinding;
import com.example.sahay.models.TodaySchedule;

import java.util.List;

public class TodayScheduleAdapter extends RecyclerView.Adapter<TodayScheduleAdapter.ViewHolder> {

    private final List<TodaySchedule> todaySchedules;

    public TodayScheduleAdapter(List<TodaySchedule> todaySchedules) {
        this.todaySchedules = todaySchedules;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemTodayScheduleBinding binding = ItemTodayScheduleBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        TodaySchedule todaySchedule = todaySchedules.get(position);
        holder.binding.serviceTitle.setText(todaySchedule.getServiceTitle());
        holder.binding.serviceDetails.setText(todaySchedule.getTime() + " • " + todaySchedule.getLocation());
        holder.binding.serviceIconTimeline.setImageResource(todaySchedule.getServiceIcon());

        boolean isExpanded = todaySchedule.isExpanded();
        holder.binding.actionButtonsLayout.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        holder.binding.activeTag.setVisibility(todaySchedule.getStatus().equals("Active") ? View.VISIBLE : View.GONE);

        holder.itemView.setOnClickListener(v -> {
            todaySchedule.setExpanded(!isExpanded);
            notifyItemChanged(position);
        });
    }

    @Override
    public int getItemCount() {
        return todaySchedules.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemTodayScheduleBinding binding;

        public ViewHolder(ItemTodayScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
