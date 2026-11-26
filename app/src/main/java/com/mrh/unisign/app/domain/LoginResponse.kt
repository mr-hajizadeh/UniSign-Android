package com.mrh.unisign.app.domain

import com.google.gson.annotations.SerializedName
import com.mrh.unisign.app.model.User

data class LoginResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String,
    val user: User
)