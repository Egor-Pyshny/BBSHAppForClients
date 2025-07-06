package com.example.bbshapp.utils

sealed class FirebaseResponse<out T> {
    object Loading: FirebaseResponse<Nothing>()

    data class Success<out T>(
        val data: T
    ): FirebaseResponse<T>()

    data class Failure(
        val errorMessage: String,
        val code: Int,
    ): FirebaseResponse<Nothing>()
}