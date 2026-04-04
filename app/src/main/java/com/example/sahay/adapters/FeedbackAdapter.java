package com.example.sahay.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.databinding.ItemFeedbackBinding;
import com.example.sahay.models.FeedbackModel;
import com.google.firebase.firestore.FirebaseFirestore;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class FeedbackAdapter extends RecyclerView.Adapter<FeedbackAdapter.ViewHolder> {

    private final List<FeedbackModel> feedbackList;
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public FeedbackAdapter(List<FeedbackModel> feedbackList) {
        this.feedbackList = feedbackList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemFeedbackBinding binding = ItemFeedbackBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        FeedbackModel feedback = feedbackList.get(position);
        holder.binding.ratingBar.setRating(feedback.getRating());
        holder.binding.feedbackMessage.setText(feedback.getMessage());

        if (feedback.getCreatedAt() != null) {
            SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
            holder.binding.feedbackDate.setText(sdf.format(feedback.getCreatedAt().toDate()));
        }

        // Fetch customer details using customerId
        db.collection("customers").document(feedback.getCustomerId()).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        String name = documentSnapshot.getString("name");
                        String image = documentSnapshot.getString("profileImage");

                        holder.binding.customerName.setText(name != null ? name : "Unknown User");
                        Glide.with(holder.itemView.getContext())
                                .load(image)
                                .placeholder(R.drawable.profile_placeholder)
                                .into(holder.binding.customerImage);
                    }
                });
    }

    @Override
    public int getItemCount() {
        return feedbackList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        private final ItemFeedbackBinding binding;

        public ViewHolder(ItemFeedbackBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }
    }
}
