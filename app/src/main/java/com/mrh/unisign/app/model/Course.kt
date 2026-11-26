package com.mrh.unisign.app.model

import com.google.gson.annotations.SerializedName


data class Course(
    val id: Int,
    @SerializedName("")
    val courseCode: String,
    @SerializedName("course_name")
    val courseName: String,
    @SerializedName("group_code")
    val groupCode: String,
    val teacher: String,
    @SerializedName("exam_date")
    val examDate: String? = null,
    @SerializedName("exam_location")
    val examLocation: String,
    val term: String,
    @SerializedName("attendance_stats")
    val attendanceStats: AttendanceStats,
) {
    data class AttendanceStats(
        @SerializedName("total_students")
        val totalStudents: Int,
        @SerializedName("present_students")
        val presentStudents: Int,
        @SerializedName("absent_students")
        val absentStudents: Int,
        @SerializedName("attendance_percentage")
        val attendancePercentage: Double,
    )
}
