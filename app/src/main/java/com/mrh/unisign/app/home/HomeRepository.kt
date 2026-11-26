package com.mrh.unisign.app.home

import android.content.Context
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.mrh.unisign.app.R
import com.mrh.unisign.app.domain.ExamCourses
import com.mrh.unisign.app.model.Course
import com.mrh.unisign.app.model.Overall
import com.mrh.unisign.app.network.ApiService
import com.mrh.unisign.app.network.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import javax.inject.Inject

class HomeRepository @Inject constructor(
    private val apiService: ApiService,
    @ApplicationContext private val context: Context,
) {

    fun getExamCourses(date: String? = null, all: String? = null): Flow<PagingData<Course>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                CoursePagingSource(apiService, date, all)
            }
        ).flow
    }

    fun searchCourse(searchQuery: String): Flow<PagingData<Course>> {
        return Pager(
            config = PagingConfig(pageSize = 10),
            pagingSourceFactory = {
                SearchPagingSource(apiService, searchQuery = searchQuery)
            }
        ).flow
    }

    suspend fun getOverall(date: String?): Overall {
        val response = apiService.getOverall(
            date = date,
        )
        return response
    }
}