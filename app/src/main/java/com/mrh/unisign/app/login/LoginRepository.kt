package com.mrh.unisign.app.login

import android.content.Context
import com.mrh.unisign.app.AppPreferences
import com.mrh.unisign.app.R
import com.mrh.unisign.app.domain.LoginRequest
import com.mrh.unisign.app.model.User
import com.mrh.unisign.app.network.ApiService
import com.mrh.unisign.app.network.Result
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import org.json.JSONObject
import retrofit2.HttpException
import javax.inject.Inject

class LoginRepository @Inject constructor(
    private val apiService: ApiService,
    private val appPreferences: AppPreferences,
    @ApplicationContext private val context: Context,
) {

    fun login(request: LoginRequest) = flow {
        emit(Result.Loading)
        try {
            emit(Result.Success(apiService.login(request)))
        } catch (e: Exception) {
            val errorMessage = if (e is HttpException) {
                val errorBody = e.response()?.errorBody()?.string()
                try {
                    val json = JSONObject(errorBody ?: "")
                    json.optString("message", context.getString(R.string.server_error))
                } catch (_: Exception) {
                    context.getString(R.string.server_error)
                }
            } else {
                e.message ?: context.getString(R.string.server_error)
            }
            emit(Result.Error(errorMessage))
        }
    }.flowOn(Dispatchers.IO)

    suspend fun saveUserInfo(token: String, user: User) {
        appPreferences.saveUserInfo(token, user)
    }

}