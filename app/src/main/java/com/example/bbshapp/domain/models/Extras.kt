package com.example.bbshapp.domain.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@SerialName("EXTRAS")
data class Extras(
    @DocumentId override val id: String = "",
    override val title: String = "",
    override val description: String? = null,
    override val imageUrl: String = "",
    override val availability: Map<String, Boolean> = emptyMap(),
//    override val dishType: DishType = DishType.EXTRAS,
    val type: DishType = DishType.EXTRAS,
    @get:Exclude override val sizes: List<SizePrice> = emptyList(),
): MenuItem
