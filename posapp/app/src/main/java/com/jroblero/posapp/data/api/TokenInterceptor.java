package com.jroblero.posapp.data.api;

import android.content.Context;

import com.jroblero.posapp.utils.SessionManager;

import java.io.IOException;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

public class TokenInterceptor implements Interceptor {

    private SessionManager session;

    public TokenInterceptor(Context context) {
        session = new SessionManager(context);
    }

    @Override
    public Response intercept(Chain chain) throws IOException {

        Request originalRequest = chain.request();

        String token = session.getToken();

        if (token != null && !token.isEmpty()) {

            Request newRequest = originalRequest.newBuilder()
                    .addHeader("Authorization", "Bearer " + token)
                    .build();

            return chain.proceed(newRequest);

        }

        return chain.proceed(originalRequest);

    }
}