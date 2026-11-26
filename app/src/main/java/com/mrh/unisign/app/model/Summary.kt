package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName

data class Summary(
    @SerializedName("total_courses")
    val totalCourses: Int = 0,
    @SerializedName("total_absences")
    val totalAbsences: Int = 0,
)