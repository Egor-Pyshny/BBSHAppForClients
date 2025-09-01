package com.example.bbshapp.domain.models

import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import kotlinx.serialization.Serializable

@Serializable
data class Order(
    val userId: String = "",
    val locationId: String = "",
    val locationName: String = "",
    val phone: String = "",
    val name: String = "",
    val time: String = "",
    val payment: String = "",
    val comment: String = "",
    @Transient val dishes: List<DishWithQuantity> = emptyList(),
    val status: OrderStatus = OrderStatus.PENDING,
    val updatedTime: Long = System.currentTimeMillis(),
    val orderNumber: Long = 0L,
)

enum class OrderStatus {
    PENDING,
    ACCEPTED,
    DECLINED,
    DONE,
}

