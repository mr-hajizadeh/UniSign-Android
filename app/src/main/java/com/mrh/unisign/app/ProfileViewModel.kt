package com.mrh.unisign.app

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrh.unisign.app.model.User
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ProfileUiState(
    val fullName: String = "",
    val email: String = "",
)

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val appPreferences: AppPreferences,
) : ViewModel() {

    private val _loggedIn = MutableStateFlow<Boolean?>(null)
    val loggedIn: StateFlow<Boolean?> = _loggedIn

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _loggedIn.value = appPreferences.getLoggedInStatus() == true
            appPreferences.userInfo.collect { userInfo ->
                userInfo?.let { user ->
                    val fullName =
                        if (user.firstname.isEmpty() && user.lastname.isEmpty()) user.username
                        else "${user.firstname} ${user.lastname}"
                    _uiState.update { it.copy(fullName = fullName, user.email) }
                }

            }
        }
    }

    suspend fun logout() {
        appPreferences.clearToken()
    }


}