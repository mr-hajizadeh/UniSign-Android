package com.mrh.unisign.app.home

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.paging.PagingData
import androidx.paging.cachedIn
import com.mrh.unisign.app.model.Overall
import com.mrh.unisign.app.ui.utils.toArabic
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject
import com.mrh.unisign.app.R
import kotlin.time.Duration.Companion.milliseconds

data class HomeUiState(
    val loading: Boolean = true,
    val date: String = "",
    val overall: Overall = Overall(),
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    repository: HomeRepository,
    private val savedStateHandle: SavedStateHandle,
    @ApplicationContext private val context: Context,
) : ViewModel() {


    private val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _savedDateFilter = savedStateHandle.getStateFlow(
        DATE_FILTER_STATE_KEY, getTodayDate()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val courses = _savedDateFilter
        .debounce(1000.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { date ->
            repository.getExamCourses(date = date, all = date)
        }.cachedIn(viewModelScope)

    val uiState: StateFlow<HomeUiState> = _savedDateFilter
        .debounce(1000.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { date ->
            flow {
                emit(HomeUiState(loading = true, date = date))
                val overall = try {
                    repository.getOverall(date)
                } catch (_: Exception) {
                    Overall()
                }
                emit(HomeUiState(loading = false, date = date, overall = overall))
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = HomeUiState()
        )

    val searchResponse = _searchQuery
        .debounce(500.milliseconds)
        .distinctUntilChanged()
        .flatMapLatest { query ->
            if (query.isBlank())
                flowOf(PagingData.empty())
            else
                repository.searchCourse(query.toArabic())
        }

    fun getTodayDate(): String {
        val todayDate = Date(System.currentTimeMillis())
        return sdf.format(todayDate)
    }

    fun setDateFilter(date: String) {
        savedStateHandle[DATE_FILTER_STATE_KEY] = date
    }

    fun getAllFilterText(dateString: String): String {
        return if (dateString.contains(FILTER_STATE_ALL_KEY))
            context.getString(R.string.all)
        else
            getTodayDate()
    }

    fun parseDate(dateString: String): Date? {
        if (dateString.isBlank()) return null

        return try {
            SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(dateString)
        } catch (e: ParseException) {
            e.printStackTrace()
            null
        }
    }

    fun formatDate(date: Date): String = sdf.format(date)

    fun changeQuery(newQuery: String) {
        _searchQuery.value = newQuery
    }

}


const val DATE_FILTER_STATE_KEY = "date_filter_state_key"
const val FILTER_STATE_ALL_KEY = "all"