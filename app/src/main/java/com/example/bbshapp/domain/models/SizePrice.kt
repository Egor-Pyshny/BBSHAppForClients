package com.example.bbshapp.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class SizePrice(
    val weight: Int = 0,
    val price: Float = 0f,
)
