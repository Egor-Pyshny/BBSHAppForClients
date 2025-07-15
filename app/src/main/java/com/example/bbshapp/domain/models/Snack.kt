package com.example.bbshapp.domain.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import kotlinx.serialization.Serializable

@Serializable
data class Snack(
    @DocumentId override val id: String = "",
    override val title: String = "",
    override val description: String? = null,
    override val imageUrl: String = "",
    override val availability: Map<String, Boolean> = emptyMap(),
//    override val dishType: DishType = DishType.SNACK,
    @get:Exclude override val sizes: List<SizePrice> = emptyList(),
    val measurementUnit: MeasurementUnit = MeasurementUnit.GRAM,
    val sauces: List<ExtrasWithQuantity> = emptyList(),
): MenuItem

enum class MeasurementUnit{
    GRAM,
    PIECE,
}