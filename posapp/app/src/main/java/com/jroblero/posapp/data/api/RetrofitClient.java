package com.jroblero.posapp.data.api;

import android.content.Context;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import okhttp3.OkHttpClient;

public class RetrofitClient {

    private static Retrofit retrofit;
    private static final String BASE_URL = "https://dummyjson.com/";

    // Ahora recibe Context para usar TokenInterceptor
    public static Retrofit getClient(Context context){

        if (retrofit == null){

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor(new TokenInterceptor(context))
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit;
    }

}