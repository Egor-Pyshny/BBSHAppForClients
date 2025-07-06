package com.example.bbshapp.ui.authSheet.domain

import android.app.Activity

data class AuthSheetUiState(
    val phoneStage: Boolean = true,
    val isActive: Boolean = true,
    val remainingTime: Int = 60,
    val code: String = "",
    val phone: String = "375",
    val activity: Activity? = null,
)
