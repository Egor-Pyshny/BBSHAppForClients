package com.example.bbshapp.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Menu(
    val shawarmas: List<Shawarma> = listOf(),
    val snacks: List<Snack> = listOf(),
    val extras: List<Extras> = listOf(),
    val sauces: List<Sauce> = listOf(),
) {
    fun filter(location: Location): Menu {
        return Menu(
            this.shawarmas.filter {
                it.availability[location.id] ?: false
            },
            this.snacks.filter {
                it.availability[location.id] ?: false
            },
            this.extras.filter {
                it.availability[location.id] ?: false
            },
            this.sauces.filter {
                it.availability[location.id] ?: false
            }
        )
    }
}

enum class DishType{
    SHAWARMA,
    SNACK,
    DRINK,
    SAUCE,
    EXTRAS,
}
