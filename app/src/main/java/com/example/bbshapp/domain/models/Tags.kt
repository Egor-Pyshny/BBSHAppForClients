package com.example.bbshapp.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Tags(
    val new: Boolean = false,
    val top: Boolean = false,
    val spicy: Boolean = false,
)
