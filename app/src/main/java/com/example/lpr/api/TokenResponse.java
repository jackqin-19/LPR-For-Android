package com.example.lpr.api;

import com.google.gson.annotations.SerializedName;

/**
 * Token响应数据模型
 */
public class TokenResponse {
    @SerializedName("access_token")
    private String accessToken;
    
    @SerializedName("expires_in")
    private int expiresIn;
    
    @SerializedName("error")
    private String error;
    
    @SerializedName("error_description")
    private String errorDescription;
    
    // Getters and Setters
    public String getAccessToken() {
        return accessToken;
    }
    
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
    
    public int getExpiresIn() {
        return expiresIn;
    }
    
    public void setExpiresIn(int expiresIn) {
        this.expiresIn = expiresIn;
    }
    
    public String getError() {
        return error;
    }
    
    public void setError(String error) {
        this.error = error;
    }
    
    public String getErrorDescription() {
        return errorDescription;
    }
    
    public void setErrorDescription(String errorDescription) {
        this.errorDescription = errorDescription;
    }
    
    public boolean isSuccess() {
        return accessToken != null;
    }
}