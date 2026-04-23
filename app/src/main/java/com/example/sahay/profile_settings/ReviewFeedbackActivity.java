package com.example.sahay.profile_settings;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.sahay.R;
import com.example.sahay.adapters.FeedbackAdapter;
import com.example.sahay.databinding.ActivityReviewFeedbackBinding;
import com.example.sahay.models.FeedbackModel;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ReviewFeedbackActivity extends AppCompatActivity {

    private ActivityReviewFeedbackBinding binding;
    private FirebaseFirestore db;
    private List<FeedbackModel> feedbackList;
    private FeedbackAdapter adapter;
    private LoadingDialog loader;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        
        binding = ActivityReviewFeedbackBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        db = FirebaseFirestore.getInstance();
        loader = new LoadingDialog(this);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        binding.backArrow.setOnClickListener(v -> finish());

        setupRecyclerView();
        fetchAllFeedbacks();
    }

    private void setupRecyclerView() {
        feedbackList = new ArrayList<>();
        adapter = new FeedbackAdapter(feedbackList);
        binding.feedbackRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        binding.feedbackRecyclerView.setAdapter(adapter);
    }

    private void fetchAllFeedbacks() {
        loader.show();
        db.collection("feedbacks")
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    loader.dismiss();
                    feedbackList.clear();
                    if (!queryDocumentSnapshots.isEmpty()) {
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            FeedbackModel feedback = doc.toObject(FeedbackModel.class);
                            feedbackList.add(feedback);
                        }
                        adapter.notifyDataSetChanged();
                        binding.feedbackRecyclerView.setVisibility(View.VISIBLE);
                        binding.noFeedbackText.setVisibility(View.GONE);
                    } else {
                        binding.feedbackRecyclerView.setVisibility(View.GONE);
                        binding.noFeedbackText.setVisibility(View.VISIBLE);
                    }
                })
                .addOnFailureListener(e -> {
                    loader.dismiss();
                    Toast.makeText(this, "Error fetching feedbacks: " + e.getMessage(),
                            Toast.LENGTH_SHORT).show();
                });
    }
}
