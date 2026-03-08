package com.jroblero.posapp.data.session;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {

    private static final String PREF_NAME = "pos_session";

    private static final String KEY_TOKEN = "token";
    private static final String KEY_REFRESH = "refresh";
    private static final String KEY_USER = "username";

    private SharedPreferences prefs;
    private SharedPreferences.Editor editor;

    public SessionManager(Context context){

        prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = prefs.edit();

    }

    public void saveSession(String token, String refresh, String username){

        editor.putString(KEY_TOKEN, token);
        editor.putString(KEY_REFRESH, refresh);
        editor.putString(KEY_USER, username);

        editor.apply();
    }

    public String getToken(){

        return prefs.getString(KEY_TOKEN,null);

    }

    public String getUsername(){

        return prefs.getString(KEY_USER,null);

    }

    public boolean isLogged(){

        return getToken()!=null;

    }

    public void logout(){

        editor.clear();
        editor.apply();

    }

}
