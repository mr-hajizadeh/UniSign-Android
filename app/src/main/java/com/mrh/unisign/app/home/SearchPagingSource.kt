package com.mrh.unisign.app.home

import androidx.paging.PagingSource
import androidx.paging.PagingState
import com.mrh.unisign.app.model.Course
import com.mrh.unisign.app.network.ApiService

class SearchPagingSource(
    private val apiService: ApiService,
    private val searchQuery: String,
) : PagingSource<Int, Course>() {

    override fun getRefreshKey(state: PagingState<Int, Course>): Int? {
        return state.anchorPosition?.let { anchorPosition ->
            state.closestPageToPosition(anchorPosition)?.prevKey?.plus(1)
                ?: state.closestPageToPosition(anchorPosition)?.nextKey?.minus(1)
        }
    }

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Course> {
        return try {
            val currentPage = params.key ?: 1
            val response = apiService.searchCourse(
                searchQuery = searchQuery
            )
            val courses = response.results
            LoadResult.Page(
                data = courses,
                prevKey = if (currentPage == 1) null else currentPage - 1,
                nextKey = if (response.nextPage == null) null else currentPage + 1
            )
        } catch (e: Exception) {
            LoadResult.Error(e)
        }
    }

}