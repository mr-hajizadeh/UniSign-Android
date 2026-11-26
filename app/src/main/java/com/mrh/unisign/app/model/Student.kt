package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName

data class Student(
    val id: Int = 0,
    @SerializedName("first_name")
    val firstName: String = "",
    @SerializedName("last_name")
    val lastName: String = "",
    @SerializedName("student_number")
    val studentNumber: String = "",
    @SerializedName("national_id")
    val nationalId: String = "",
    @SerializedName("entry_term")
    val entryTerm: String = "",
    val gender: String = "",
    @SerializedName("major_code")
    val majorCode: String = "",
    @SerializedName("major_name")
    val majorName: String = "",
    @SerializedName("enrollment_date")
    val enrollmentDate: String = "",
    @SerializedName("photo_url")
    val photoUrl: String = "",
    val signature: Signature? = null,
)
