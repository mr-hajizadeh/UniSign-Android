package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName

data class Attendance(
    @SerializedName("total_students")
    val totalStudents: Int = 0,
    @SerializedName("present_students")
    val presentStudents: Int = 0,
    @SerializedName("present_students")
    val absentStudents: Int = 0,
    @SerializedName("present_students")
    val attendancePercentage: Double = 0.0,
)