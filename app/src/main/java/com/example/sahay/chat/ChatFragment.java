package com.example.sahay.chat;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.bumptech.glide.Glide;
import com.example.sahay.R;
import com.example.sahay.adapters.ChatAdapter;
import com.example.sahay.databinding.FragmentChatBinding;
import com.example.sahay.models.BookingModel;
import com.example.sahay.models.ChatMessage;
import com.example.sahay.utils.BookingStatus;
import com.example.sahay.utils.LoadingDialog;
import com.google.firebase.Timestamp;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QueryDocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class ChatFragment extends Fragment {
    private static final int CALL_PERMISSION_REQUEST_CODE = 101;
    private FragmentChatBinding binding;
    private FirebaseFirestore db;
    private FirebaseAuth mAuth;
    private String currentUserId;
    private String userRole;
    private String bookingId;
    private List<ChatMessage> messages = new ArrayList<>();
    private ChatAdapter adapter;
    private ListenerRegistration chatListener;
    private String phoneToCall = "";
    private LoadingDialog loader;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        db = FirebaseFirestore.getInstance();
        mAuth = FirebaseAuth.getInstance();
        currentUserId = mAuth.getUid();
        loader = new LoadingDialog(requireContext());
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        setupRecyclerView();
        loader.show();
        fetchUserRoleAndActiveBooking();

        binding.sendButton.setOnClickListener(v -> sendMessage());
    }

    private void setupRecyclerView() {
        adapter = new ChatAdapter(messages, currentUserId);
        LinearLayoutManager layoutManager = new LinearLayoutManager(getContext());
        layoutManager.setStackFromEnd(true);
        binding.chatRecyclerView.setLayoutManager(layoutManager);
        binding.chatRecyclerView.setAdapter(adapter);
    }

    private void fetchUserRoleAndActiveBooking() {
        if (currentUserId == null) {
            loader.dismiss();
            return;
        }

        db.collection("users").document(currentUserId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        userRole = documentSnapshot.getString("userType");
                        findActiveBooking();
                    } else {
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void findActiveBooking() {
        String idField = "customer".equals(userRole) ? "customerId" : "helperId";
        
        db.collection("bookings")
                .whereEqualTo(idField, currentUserId)
                .whereEqualTo("status", BookingStatus.ACTIVE.getValue())
                .limit(1)
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (binding == null) {
                        loader.dismiss();
                        return;
                    }
                    if (!queryDocumentSnapshots.isEmpty()) {
                        binding.activeChatContainer.setVisibility(View.VISIBLE);
                        binding.inactiveChatContainer.setVisibility(View.GONE);
                        
                        bookingId = queryDocumentSnapshots.getDocuments().get(0).getId();
                        BookingModel booking = queryDocumentSnapshots.getDocuments().get(0).toObject(BookingModel.class);
                        if (booking != null) {
                            setupChatHeader(booking);
                            listenForMessages();
                        } else {
                            loader.dismiss();
                        }
                    } else {
                        binding.activeChatContainer.setVisibility(View.GONE);
                        binding.inactiveChatContainer.setVisibility(View.VISIBLE);
                        loader.dismiss();
                    }
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void setupChatHeader(BookingModel booking) {
        String otherUserId = "customer".equals(userRole) ? booking.getHelperId() : booking.getCustomerId();
        String otherUserCollection = "customer".equals(userRole) ? "helpers" : "customers";

        db.collection(otherUserCollection).document(otherUserId).get()
                .addOnSuccessListener(doc -> {
                    if (binding == null) {
                        loader.dismiss();
                        return;
                    }
                    if (doc.exists()) {
                        String name = doc.getString("name");
                        String image = doc.getString("profileImage");
                        String phone = doc.getString("phone");
                        
                        binding.profileName.setText(name);
                        Glide.with(this)
                                .load(image)
                                .placeholder(R.drawable.profile_placeholder)
                                .into(binding.profileImage);

                        binding.callIcon.setOnClickListener(v -> checkPermissionAndCall(phone));
                    }
                    loader.dismiss();
                })
                .addOnFailureListener(e -> loader.dismiss());
    }

    private void listenForMessages() {
        if (bookingId == null) return;

        chatListener = db.collection("bookings").document(bookingId)
                .collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .addSnapshotListener((value, error) -> {
                    if (error != null) {
                        Log.e("ChatFragment", "Listen failed.", error);
                        return;
                    }

                    if (value != null) {
                        messages.clear();
                        for (QueryDocumentSnapshot doc : value) {
                            messages.add(doc.toObject(ChatMessage.class));
                        }
                        adapter.notifyDataSetChanged();
                        if (!messages.isEmpty()) {
                            binding.chatRecyclerView.smoothScrollToPosition(messages.size() - 1);
                        }
                    }
                });
    }

    private void sendMessage() {
        String messageText = binding.messageEditText.getText().toString().trim();
        if (messageText.isEmpty() || bookingId == null) return;

        String messageId = db.collection("bookings").document(bookingId)
                .collection("messages").document().getId();

        ChatMessage chatMessage = new ChatMessage(
                messageId,
                currentUserId,
                userRole,
                messageText,
                Timestamp.now()
        );

        binding.messageEditText.setText("");

        db.collection("bookings").document(bookingId)
                .collection("messages").document(messageId)
                .set(chatMessage)
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(), "Failed to send message", Toast.LENGTH_SHORT).show();
                });
    }

    private void checkPermissionAndCall(String phoneNumber) {
        if (phoneNumber == null || phoneNumber.isEmpty()) {
            Toast.makeText(requireContext(), "Phone number not available", Toast.LENGTH_SHORT).show();
            return;
        }
        phoneToCall = phoneNumber;
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CALL_PHONE) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(requireActivity(), new String[]{Manifest.permission.CALL_PHONE}, CALL_PERMISSION_REQUEST_CODE);
        } else {
            makePhoneCall(phoneNumber);
        }
    }

    private void makePhoneCall(String phoneNumber) {
        Intent intent = new Intent(Intent.ACTION_CALL);
        intent.setData(Uri.parse("tel:" + phoneNumber));
        startActivity(intent);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CALL_PERMISSION_REQUEST_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                makePhoneCall(phoneToCall);
            } else {
                Toast.makeText(requireContext(), "Permission DENIED", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (chatListener != null) {
            chatListener.remove();
        }
        binding = null;
    }
}
