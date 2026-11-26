package com.mrh.unisign.app.login

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mrh.unisign.app.R
import com.mrh.unisign.app.domain.LoginRequest
import com.mrh.unisign.app.network.Result
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LoginUiState(
    val loading: Boolean = false,
    val isLoginSuccess: Boolean = false,
    val username: String = "",
    val password: String = "",
    val message: String? = null,
)

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: LoginRepository,
    @ApplicationContext private val context: Context,
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun login() {
        viewModelScope.launch {
            repository.login(
                LoginRequest(
                    _uiState.value.username,
                    _uiState.value.password
                )
            ).collect { result ->
                when (result) {
                    is Result.Loading -> _uiState.update { it.copy(loading = true) }
                    is Result.Success -> {
                        val response = result.response
                        repository.saveUserInfo(response.accessToken, response.user)
                        _uiState.update {
                            it.copy(
                                loading = false,
                                isLoginSuccess = true,
                                message = context.getString(R.string.welcome_back)
                            )
                        }
                    }

                    is Result.Error -> _uiState.update {
                        it.copy(
                            loading = false,
                            message = result.message
                        )
                    }
                }
            }
        }
    }

    fun setUsername(username: String) {
        _uiState.update { it.copy(username = username) }
    }

    fun setPassword(password: String) {
        _uiState.update { it.copy(password = password) }
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }

}