package com.jroblero.posapp.presenter;

import android.content.Context;

import com.jroblero.posapp.data.model.LoginResponse;
import com.jroblero.posapp.data.repository.AuthRepository;
import com.jroblero.posapp.view.login.LoginView;

public class LoginPresenter {

    private LoginView view;
    private AuthRepository repository;

    public LoginPresenter(Context context, LoginView view){

        this.view = view;
        repository = new AuthRepository(context);

    }

    public void login(String user, String pass){

        view.showLoading();

        repository.login(user, pass, new AuthRepository.LoginCallback() {

            @Override
            public void onSuccess(LoginResponse response) {

                view.hideLoading();

                // enviamos el objeto completo al View
                view.onLoginSuccess(response);

            }

            @Override
            public void onError(String message) {

                view.hideLoading();

                view.onLoginError(message);

            }

        });

    }

}