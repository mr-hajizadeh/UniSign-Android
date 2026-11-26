package com.mrh.unisign.app.network

import com.mrh.unisign.app.domain.CourseStudents
import com.mrh.unisign.app.domain.ExamCourses
import com.mrh.unisign.app.domain.LoginRequest
import com.mrh.unisign.app.domain.LoginResponse
import com.mrh.unisign.app.domain.SaveSignature
import com.mrh.unisign.app.model.Overall
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {

    @POST("/api/login/")
    suspend fun login(@Body request: LoginRequest): LoginResponse

    @GET("/api/courses/exam-dates/")
    suspend fun getExamCourses(
        @Query("date") date: String? = null,
        @Query("all") all: String? = null,
        @Query("page") page: Int = 1,
        @Query("Page_size") pageSize: Int = 10,
    ): ExamCourses

    @GET("/api/statistics/overall/")
    suspend fun getOverall(
        @Query("date") date: String? = null,
    ): Overall

    @GET("api/courses/{courseId}/students/")
    suspend fun getCourseStudent(
        @Path("courseId") courseId: Int,
        @Query("page") page: Int = 1,
        @Query("Page_size") pageSize: Int = 10,
    ): CourseStudents

    @Multipart
    @POST("api/students/{studentId}/signature/{courseId}/")
    suspend fun saveSignature(
        @Path("studentId") studentId: Int,
        @Path("courseId") courseId: Int,
        @Part image: MultipartBody.Part,
    ): SaveSignature

    @GET("/api/courses/search/")
    suspend fun searchCourse(
        @Query("q") searchQuery: String,
    ): ExamCourses
}