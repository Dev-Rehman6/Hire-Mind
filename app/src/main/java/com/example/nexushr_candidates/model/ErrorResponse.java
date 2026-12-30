package com.example.nexushr_candidates.model;

import com.google.gson.annotations.SerializedName;

public class ErrorResponse {

    @SerializedName(value = "message", alternate = {"error", "details", "errorMessage"})
    private String message;

    @SerializedName("status")
    private int status;

    public ErrorResponse() {
    }

    public ErrorResponse(String message, int status) {
        this.message = message;
        this.status = status;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }
}