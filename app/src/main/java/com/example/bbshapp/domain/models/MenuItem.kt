package com.example.bbshapp.domain.models

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Serializable
@Polymorphic
sealed interface MenuItem {
    val id: String
    val title: String
    val imageUrl: String
    val description: String?
    val sizes: List<SizePrice>
    val availability: Map<String, Boolean>
//    val dishType: DishType
}