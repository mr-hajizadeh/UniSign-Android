package com.mrh.unisign.app.domain

import com.google.gson.annotations.SerializedName
import com.mrh.unisign.app.model.Course

data class ExamCourses(
    val count: Int,
    @SerializedName("total_pages")
    val totalPages: Int,
    @SerializedName("current_page")
    val currentPage: Int,
    @SerializedName("next_page")
    val nextPage: Int? = null,
    @SerializedName("previous_page")
    val previousPage: Int? = null,
    val results: List<Course>,
)