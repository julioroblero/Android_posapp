package com.jroblero.posapp.utils;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private SharedPreferences prefs;

    public SessionManager(Context context){
        prefs = context.getSharedPreferences("SESSION", Context.MODE_PRIVATE);
    }

    // Guardar login
    public void saveLogin(String username, String token){

        prefs.edit()
                .putBoolean("logged", true)
                .putString("username", username)
                .putString("token", token)
                .apply();

    }

    // Verificar si hay sesión activa
    public boolean isLogged(){
        return prefs.getBoolean("logged", false);
    }

    // Obtener username
    public String getUsername(){
        return prefs.getString("username", "");
    }

    // Obtener token
    public String getToken(){
        return prefs.getString("token", "");
    }

    // Cerrar sesión y eliminar token
    public void logout(){
        prefs.edit().clear().apply();
    }

}