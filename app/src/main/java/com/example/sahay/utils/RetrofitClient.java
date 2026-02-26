package com.example.sahay.utils;

import com.example.sahay.network.CloudinaryService;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class RetrofitClient {

    private static final String BASE_URL = "https://api.cloudinary.com/";
    private static Retrofit retrofit = null;

    public static CloudinaryService getCloudinaryService() {

        if (retrofit == null) {
            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(CloudinaryService.class);
    }
}