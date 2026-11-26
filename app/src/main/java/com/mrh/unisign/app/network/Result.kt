package com.mrh.unisign.app.network

sealed class Result<out T> {
    data object Loading : Result<Nothing>()
    data class Success<out T>(val response: T) : Result<T>()
    data class Error(val message: String) : Result<Nothing>()
}