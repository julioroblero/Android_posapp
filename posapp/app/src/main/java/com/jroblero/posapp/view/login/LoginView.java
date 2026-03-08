package com.jroblero.posapp.view.login;

import com.jroblero.posapp.data.model.LoginResponse;

public interface LoginView {

    void showLoading();

    void hideLoading();

    void onLoginSuccess(LoginResponse response);

    void onLoginError(String message);

}
