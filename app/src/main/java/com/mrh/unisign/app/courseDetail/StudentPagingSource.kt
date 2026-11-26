package com.mrh.unisign.app.courseDetail

import androidx.paging.PagingData
import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.mrh.unisign.app.model.Student
import com.mrh.unisign.app.network.ApiService

class StudentPagingSource(
    private val apiService: ApiService,
    private val courseId: Int,
) : PagingSource<Int, Student>() {
    override fun getRefreshKey(state: PagingState<Int, Student>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Student> {
        return try {
            val currentPage = params.key ?: 1
            val response = apiService.getCourseStudent(
                courseId = courseId,
                page = currentPage,
                pageSize = params.loadSize
            )
            val students = response.results
            LoadResult.Page(
                data = students,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (response.nextPage == null) null else currentPage + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }
}