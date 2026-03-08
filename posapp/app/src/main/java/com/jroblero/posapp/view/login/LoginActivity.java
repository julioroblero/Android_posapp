package com.jroblero.posapp.view.login;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.jroblero.posapp.R;
import com.jroblero.posapp.data.model.LoginResponse;
import com.jroblero.posapp.presenter.LoginPresenter;
import com.jroblero.posapp.realtime.FirebaseCommandListener;
import com.jroblero.posapp.utils.SessionManager;
import com.jroblero.posapp.view.home.HomeActivity;

import com.jroblero.posapp.data.local.DatabaseHelper;
import android.database.sqlite.SQLiteDatabase;

public class LoginActivity extends AppCompatActivity implements LoginView {

    private EditText etUser;
    private EditText etPass;
    private Button btnLogin;
    private ProgressBar progressBar;

    private LoginPresenter presenter;
    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etUser = findViewById(R.id.etUser);
        etPass = findViewById(R.id.etPass);
        btnLogin = findViewById(R.id.btnLogin);
        progressBar = findViewById(R.id.progressBar);

        session = new SessionManager(this);



        try {

            SQLiteDatabase db = DatabaseHelper.openDatabase(this);

            if (db != null) {
                System.out.println("Base de datos abierta correctamente");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }



        // Si existe sesión activa saltar login
        if(session.isLogged()){

            Intent intent = new Intent(this, HomeActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
            return;

        }

        presenter = new LoginPresenter(this, this);

        btnLogin.setOnClickListener(v -> {

            String user = etUser.getText().toString().trim();
            String pass = etPass.getText().toString().trim();

            if(user.isEmpty() || pass.isEmpty()){

                Toast.makeText(this,"Ingrese usuario y contraseña",Toast.LENGTH_SHORT).show();
                return;

            }

            presenter.login(user,pass);

        });

    }

    @Override
    public void showLoading() {

        progressBar.setVisibility(android.view.View.VISIBLE);

    }

    @Override
    public void hideLoading() {

        progressBar.setVisibility(android.view.View.GONE);

    }

    @Override
    public void onLoginSuccess(LoginResponse response) {

        // guardar sesión
        session.saveLogin(response.getUsername(), response.getAccessToken());

        Intent intent = new Intent(this, HomeActivity.class);
        intent.putExtra("username", response.getUsername());

        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                Intent.FLAG_ACTIVITY_CLEAR_TASK);

        startActivity(intent);

        finish();

    }

    @Override
    public void onLoginError(String message) {

        Toast.makeText(this, message, Toast.LENGTH_LONG).show();

    }

}