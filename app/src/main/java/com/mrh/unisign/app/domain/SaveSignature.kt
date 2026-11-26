package com.mrh.unisign.app.domain

import com.google.gson.annotations.SerializedName

data class SaveSignature(
    val id: Int,
    val student: Int,
    val course: Int,
    @SerializedName("signed_by")
    val signedBy: Int,
    @SerializedName("signed_by_fullname")
    val signedByFullName: String,
    @SerializedName("signature_image")
    val signatureImage: String,
    @SerializedName("signature_image_url")
    val signatureImageUrl: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("created_at_jalali")
    val createdAtJalali: String,
)