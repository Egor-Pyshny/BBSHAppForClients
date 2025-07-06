package com.example.bbshapp.utils

fun firebaseExceptionHandler(ex: Exception): FirebaseResponse.Failure {
    return FirebaseResponse.Failure(ex.message ?: "Unknown Error", 400)
}
