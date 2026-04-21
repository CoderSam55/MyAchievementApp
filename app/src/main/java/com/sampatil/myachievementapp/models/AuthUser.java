package com.sampatil.myachievementapp.models;

import com.google.gson.annotations.SerializedName;

public class AuthUser {
    @SerializedName("id")
    private String id;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
}
