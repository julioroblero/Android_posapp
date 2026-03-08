package com.jroblero.posapp.view.home;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.jroblero.posapp.R;
import com.jroblero.posapp.utils.SessionManager;
import com.jroblero.posapp.view.login.LoginActivity;
import com.jroblero.posapp.view.products.ProductActivity;

public class HomeActivity extends AppCompatActivity {

    private TextView tvUser;
    private Button btnLogout;
    private Button btnNueva;

    private SessionManager session;

    @Override
    protected void onCreate(Bundle savedInstanceState) {

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        session = new SessionManager(this);

        tvUser = findViewById(R.id.tvUser);
        btnLogout = findViewById(R.id.btnLogout);
        btnNueva = findViewById(R.id.btnNueva);

        // Verificar sesión activa
        if (!session.isLogged()) {

            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);
            finish();
            return;
        }

        // Obtener username desde sesión
        final String username = session.getUsername();

        tvUser.setText("Usuario: " + username);

        // Botón nueva ventana
        btnNueva.setOnClickListener(v -> {
            //tvUser.setText("Nueva ventana abierta - Usuario: " + username);
            Intent intent = new Intent(HomeActivity.this, ProductActivity.class);
            intent.putExtra("username", session.getUsername());
            startActivity(intent);
        });

        // Botón cerrar sesión
        btnLogout.setOnClickListener(v -> {

            // a) eliminar token y sesión
            session.logout();

            // b) redirigir a login
            Intent intent = new Intent(HomeActivity.this, LoginActivity.class);

            // c) limpiar back stack
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK |
                    Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            finish();

        });

    }
}