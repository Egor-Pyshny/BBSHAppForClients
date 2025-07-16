package com.example.bbshapp.domain.models

import kotlinx.serialization.Polymorphic
import kotlinx.serialization.Serializable

@Polymorphic
@Serializable
sealed interface MenuItem {
    val id: String
    val title: String
    val imageUrl: String
    val description: String?
    var sizes: List<SizePrice>
    val availability: Map<String, Boolean>
//    val dishType: DishType
}