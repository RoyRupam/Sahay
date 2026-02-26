package com.example.sahay.network;

import com.example.sahay.models.CloudinaryResponse;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;

public interface CloudinaryService {
    @Multipart
    @POST("v1_1/dqrirsmbq/image/upload")
    Call<CloudinaryResponse> uploadImage(
            @Part MultipartBody.Part file,
            @Part("upload_preset") RequestBody uploadPreset,
            @Part("public_id") RequestBody publicId
    );
}
