package com.sampatil.myachievementapp.models;

import com.google.gson.annotations.SerializedName;

public class AuthResponse {
    @SerializedName("access_token")
    private String access_token;
    
    @SerializedName("user")
    private AuthUser user;

    public String getAccessToken() { return access_token; }
    public void setAccessToken(String access_token) { this.access_token = access_token; }

    public AuthUser getUser() { return user; }
    public void setUser(AuthUser user) { this.user = user; }
}
