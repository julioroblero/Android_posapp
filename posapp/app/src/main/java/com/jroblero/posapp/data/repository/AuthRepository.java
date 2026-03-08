package com.jroblero.posapp.data.repository;

import android.content.Context;

import com.jroblero.posapp.data.api.AuthApi;
import com.jroblero.posapp.data.api.RetrofitClient;
import com.jroblero.posapp.data.model.LoginRequest;
import com.jroblero.posapp.data.model.LoginResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepository {

    private AuthApi api;

    public AuthRepository(Context context){

        api = RetrofitClient
                .getClient(context)
                .create(AuthApi.class);

    }

    public void login(String user, String pass, final LoginCallback callback){

        LoginRequest request = new LoginRequest(user, pass);

        api.login(request).enqueue(new Callback<LoginResponse>() {

            @Override
            public void onResponse(Call<LoginResponse> call, Response<LoginResponse> response) {

                if (response.isSuccessful() && response.body() != null) {

                    callback.onSuccess(response.body());

                } else {

                    callback.onError("Credenciales incorrectas");

                }

            }

            @Override
            public void onFailure(Call<LoginResponse> call, Throwable t) {

                callback.onError("Error de conexión: " + t.getMessage());

            }

        });

    }

    public interface LoginCallback {

        void onSuccess(LoginResponse response);

        void onError(String message);

    }

}