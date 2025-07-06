package com.example.bbshapp.domain.models

import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val userId: String = "",
    val locationId: String = "",
    val phone: String = "",
    val name: String = "",
    val time: String = "",
    val payment: String = "",
    val comment: String = "",
    val dishes: List<DishWithQuantity> = emptyList(),
)

