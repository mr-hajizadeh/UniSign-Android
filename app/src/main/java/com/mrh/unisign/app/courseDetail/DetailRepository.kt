package com.mrh.unisign.app.courseDetail

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.mrh.unisign.app.model.Student
import com.mrh.unisign.app.network.ApiService
import com.mrh.unisign.app.network.Result
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import org.json.JSONObject
import retrofit2.HttpException
import java.io.File
import javax.inject.Inject

class DetailRepository @Inject constructor(private val apiService: ApiService) {

    private var currentPagingSource: StudentPagingSource? = null

    fun getCourseStudent(courseId: Int): Flow<PagingData<Student>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                StudentPagingSource(apiService = apiService, courseId = courseId).also {
                    currentPagingSource = it
                }
            }
        ).flow
    }

    fun invalidateStudentsPaging() {
        currentPagingSource?.invalidate()
    }

    fun saveSignature(studentId: Int, courseId: Int, file: File) = flow {
        val requestFile = file.asRequestBody("image/png".toMediaTypeOrNull())
        val multipart = MultipartBody.Part.createFormData("image", file.name, requestFile)

        emit(Result.Loading)

        try {
            val response = apiService.saveSignature(studentId, courseId, multipart)
            emit(Result.Success(response))
        } catch (e: Exception) {
            if (e is HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                try {
                    val json = JSONObject(errorBody ?: "")
                    val message = json.optString("message", "خطای ناشناخته")
                    emit(Result.Error(message))
                } catch (_: Exception) {
                    emit(Result.Error("خطایی رخ داده است"))
                }
            } else {
                emit(Result.Error(e.message ?: "خطایی رخ داده است"))
            }
        }
    }


}