package com.jroblero.posapp.data.api;

import com.jroblero.posapp.data.model.LoginRequest;
import com.jroblero.posapp.data.model.LoginResponse;
import com.jroblero.posapp.data.model.ProductsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;

public interface AuthApi {

    @POST("auth/login")
    Call<LoginResponse> login(@Body LoginRequest request);

    @GET("products")
    Call<ProductsResponse> getProducts();

}
