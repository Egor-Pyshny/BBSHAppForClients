package com.example.bbshapp.ui.carousel_screen.domain

import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.SizePrice

data class CarouselUiState(
    val index: Int = 0,
    val quantityMap: MutableMap<String, Int> = mutableMapOf(),
    val priceMap: MutableMap<String, SizePrice> = mutableMapOf(),
    val extrasMap: MutableMap<String, MutableMap<String, Int>> = mutableMapOf()
)
