package com.example.sahay.admin;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.sahay.R;
import com.example.sahay.models.CloudinaryResponse;
import com.example.sahay.models.ServiceModel;
import com.example.sahay.network.CloudinaryService;
import com.example.sahay.utils.RetrofitClient;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;
import com.google.firebase.Timestamp;
import com.google.firebase.firestore.FirebaseFirestore;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import de.hdodenhof.circleimageview.CircleImageView;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddEditServiceBottomSheet extends BottomSheetDialogFragment {

    private EditText nameInput, descInput, priceInput;
    private CircleImageView serviceImage;
    private Button saveButton;
    private ImageView backArrow, editImageButton;
    private ProgressBar progressBar;

    private Uri imageUri;
    private CloudinaryService cloudinaryService;

    private FirebaseFirestore firestore;

    // Placeholder for edit mode
    private boolean isEditMode = false;
    private String existingServiceId = null;
    private String existingPublicId = null;

    private final ActivityResultLauncher<Intent> imagePickerLauncher =
            registerForActivityResult(
                    new ActivityResultContracts.StartActivityForResult(),
                    result -> {
                        if (result.getResultCode() == Activity.RESULT_OK &&
                                result.getData() != null) {
                            imageUri = result.getData().getData();
                            serviceImage.setImageURI(imageUri);
                        }
                    });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.bottom_sheet_add_edit_service, container, false);

        nameInput = view.findViewById(R.id.service_name_input);
        descInput = view.findViewById(R.id.service_description_input);
        priceInput = view.findViewById(R.id.service_price_input);
        serviceImage = view.findViewById(R.id.service_image);
        editImageButton = view.findViewById(R.id.edit_image_button);
        saveButton = view.findViewById(R.id.save_button);
        backArrow = view.findViewById(R.id.back_arrow);

        firestore = FirebaseFirestore.getInstance();
        cloudinaryService = RetrofitClient.getCloudinaryService();

        editImageButton.setOnClickListener(v -> openImagePicker());

        saveButton.setOnClickListener(v -> validateAndProceed());

        backArrow.setOnClickListener(v -> dismiss());

        return view;
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        imagePickerLauncher.launch(intent);
    }

    private void validateAndProceed() {

        String name = nameInput.getText().toString().trim();
        String desc = descInput.getText().toString().trim();
        String priceStr = priceInput.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            nameInput.setError("Service name required");
            return;
        }

        if (TextUtils.isEmpty(desc)) {
            descInput.setError("Description required");
            return;
        }

        if (TextUtils.isEmpty(priceStr)) {
            priceInput.setError("Price required");
            return;
        }

        if (!priceStr.matches("\\d+")) {
            priceInput.setError("Enter valid number");
            return;
        }

        if (!isEditMode && imageUri == null) {
            Toast.makeText(getContext(), "Select service image", Toast.LENGTH_SHORT).show();
            return;
        }

        if (imageUri != null) {
            uploadImageToCloudinary(name, desc, priceStr);
        } else {
            // Edit without changing image
            updateService(name, desc, priceStr, null, null);
        }
    }

    private void uploadImageToCloudinary(String name, String desc, String price) {

        try {

            InputStream inputStream = requireContext().getContentResolver().openInputStream(imageUri);

            byte[] buffer = new byte[8192];
            int bytesRead;
            ByteArrayOutputStream outputStream = new ByteArrayOutputStream();

            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }

            byte[] imageBytes = outputStream.toByteArray();

            RequestBody requestFile =
                    RequestBody.create(MediaType.parse("image/*"), imageBytes);

            MultipartBody.Part body =
                    MultipartBody.Part.createFormData("file", "service_image", requestFile);

            RequestBody preset =
                    RequestBody.create(MediaType.parse("text/plain"), "ImageStorage");

            String uniqueId = UUID.randomUUID().toString();

            RequestBody publicId =
                    RequestBody.create(
                            MediaType.parse("text/plain"),
                            "sahay/services/" + uniqueId
                    );

            Call<CloudinaryResponse> call =
                    cloudinaryService.uploadImage(body, preset, publicId);

            call.enqueue(new Callback<CloudinaryResponse>() {
                @Override
                public void onResponse(Call<CloudinaryResponse> call,
                                       Response<CloudinaryResponse> response) {

                    if (response.isSuccessful() && response.body() != null) {

                        String imageUrl = response.body().getSecure_url();
                        String publicId = response.body().getPublic_id();

                        createService(uniqueId, name, desc, price, imageUrl, publicId);

                    } else {
                        Toast.makeText(getContext(),
                                "Upload error: " + response.code(),
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onFailure(Call<CloudinaryResponse> call, Throwable t) {
                    Toast.makeText(getContext(),
                            "Upload failed: " + t.getMessage(),
                            Toast.LENGTH_LONG).show();
                }
            });

            inputStream.close();
        } catch (Exception e) {
            Toast.makeText(getContext(),
                    "Error: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
        }
    }

    private void createService(String serviceId, String name, String desc, String price, String imageUrl, String publicId) {

        ServiceModel service = new ServiceModel(
                serviceId,
                name,
                desc,
                Integer.parseInt(price),
                imageUrl,
                publicId,
                Timestamp.now()
        );

        firestore.collection("services")
                .document(serviceId)
                .set(service)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(),
                            "Service Added", Toast.LENGTH_SHORT).show();
                    dismiss();
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(getContext(),
                            "Firestore error: " + e.getMessage(),
                            Toast.LENGTH_LONG).show();
                });
    }

    private void updateService(String name, String desc, String price, String imageUrl, String publicId) {

        Map<String, Object> updates = new HashMap<>();
        updates.put("name", name);
        updates.put("description", desc);
        updates.put("price", Integer.parseInt(price));

        if (imageUrl != null) {
            updates.put("image", imageUrl);
            updates.put("imagePublicId", publicId);
        }

        firestore.collection("services")
                .document(existingServiceId)
                .update(updates)
                .addOnSuccessListener(unused -> {
                    Toast.makeText(getContext(),
                            "Service Updated", Toast.LENGTH_SHORT).show();
                    dismiss();
                });
    }

    // DELETE PLACEHOLDER
    private void deleteService() {
        // 1. Delete from Firestore
        // 2. Call Cloudinary destroy API using existingPublicId
    }
}