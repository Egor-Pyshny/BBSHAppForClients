package com.example.bbshapp.ui.profile.domain

import com.example.bbshapp.domain.models.User

data class ProfileUiState(
    val isSignedIn: Boolean = false,
    val user: User? = null,
)