package com.example.bbshapp.domain.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.PropertyName
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@SerialName("SHAWARMA")
@Serializable
data class Shawarma(
    @DocumentId override val id: String = "",
    override val title: String = "",
    override val description: String = "",
    override val imageUrl: String = "",
//    override val dishType: DishType = DishType.SHAWARMA,
    override val availability: Map<String, Boolean> = emptyMap(),
    override var sizes: List<SizePrice> = emptyList(),
    val tags: Tags = Tags(),
    val extras: List<ExtrasWithQuantity> = emptyList(),
): MenuItem

@Serializable
data class ExtrasWithQuantity(
    val item: MenuItem,
    val quantity: Int,
    val price: SizePrice,
    val itemId: String,
)