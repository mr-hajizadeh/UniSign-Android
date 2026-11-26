package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName

data class Overall(
    @SerializedName("total_courses")
    val totalCourses: Int = 0,
    @SerializedName("total_students")
    val totalStudents: Int = 0,
    @SerializedName("total_present")
    val totalPresent: Int = 0,
    @SerializedName("total_absent")
    val totalAbsent: Int = 0,
    @SerializedName("overall_attendance_percentage")
    val overallAttendancePercentage: Double = 0.0,
)