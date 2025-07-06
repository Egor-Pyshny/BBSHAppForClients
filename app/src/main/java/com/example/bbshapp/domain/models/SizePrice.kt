package com.example.bbshapp.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class SizePrice(
    val weight: Int,
    val price: Float,
)
