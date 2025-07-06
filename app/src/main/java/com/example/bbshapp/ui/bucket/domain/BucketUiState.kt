package com.example.bbshapp.ui.bucket.domain

import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.SizePrice
import kotlinx.serialization.Serializable

@Serializable
data class BucketUiState(
    val dishes: List<DishWithQuantity> = emptyList(),
    val name: String = "",
    val phone: String = "",
    val time: String = "",
    val payment: String = "",
    val comment: String = "",
)

@Serializable
data class DishWithQuantity(
    var quantity: Int,
    val dish: MenuItem,
    val price: SizePrice,
    val itemId: String,
) {
    fun add(value: Int): DishWithQuantity {
        return copy(quantity = Math.min(this.quantity + value, 99))
    }
}