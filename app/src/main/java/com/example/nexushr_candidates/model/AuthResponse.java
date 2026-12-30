package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {

    @SerializedName(value = "token", alternate = {"accessToken", "jwt", "jwtToken"})
    private String token;

    @SerializedName("tokenType")
    private String tokenType;

    @SerializedName("message")
    private String message;

    @SerializedName(value = "userId", alternate = {"id"})
    private String userId;

    @SerializedName("email")
    private String email;

    @SerializedName(value = "fullName", alternate = {"name"})
    private String fullName;

    public AuthResponse() {
    }

    public AuthResponse(String token, String tokenType, String message, String userId, String email, String fullName) {
        this.token = token;
        this.tokenType = tokenType;
        this.message = message;
        this.userId = userId;
        this.email = email;
        this.fullName = fullName;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public String getTokenType() {
        return tokenType != null ? tokenType : "Bearer";
    }

    public void setTokenType(String tokenType) {
        this.tokenType = tokenType;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName;
    }
}