package com.jroblero.posapp.data.model;

public class LoginResponse {

    private String accessToken;
    private String refreshToken;

    private int id;
    private String username;
    private String email;

    private String firstName;
    private String lastName;

    private String gender;
    private String image;

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public int getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getGender() {
        return gender;
    }

    public String getImage() {
        return image;
    }
}
