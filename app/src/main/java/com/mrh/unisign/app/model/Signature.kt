package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName

data class Signature(
    val id: Int = 0,
    @SerializedName("signature_image_url")
    val signatureImageUrl: String = "",
    @SerializedName("created_at")
    val createdAt: String = "",
    @SerializedName("created_at_jalali")
    val createdAtJalali: String = "",
    @SerializedName("signed_by")
    val signedBy: SignedBy? = null,
){
    data class SignedBy(
        val id: Int,
        val username: String,
        @SerializedName("first_name")
        val firstname: String,
        @SerializedName("last_name")
        val lastname: String,
        @SerializedName("full_name")
        val fullName: String
    )
}