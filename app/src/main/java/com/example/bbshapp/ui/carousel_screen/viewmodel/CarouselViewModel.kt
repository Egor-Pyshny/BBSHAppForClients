package com.example.bbshapp.ui.carousel_screen.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.ui.bucket.domain.BucketUiState
import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import com.example.bbshapp.ui.carousel_screen.domain.CarouselUiState
import com.example.bbshapp.ui.main.domain.MenuUiState
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import javax.inject.Inject

@HiltViewModel
class CarouselViewModel@Inject constructor(): BaseViewModel() {
    private val _uiState = MutableStateFlow<CarouselUiState>(CarouselUiState())
    val uiState: StateFlow<CarouselUiState> = _uiState.asStateFlow()

    fun setSelectedIndex(value: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                index = value
            )
        }
    }

    fun setQuantity(id: String, value: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                quantityMap = currentState.quantityMap.toMutableMap().apply {
                    val currentValue = this[id]
                    this[id] = if (currentValue == null || currentValue == 0) {
                        1 + value
                    } else {
                        currentValue + value
                    }
                }
            )
        }
    }

    fun setSelectedPrice(id: String, value: SizePrice) {
        _uiState.update { currentState ->
            currentState.copy(
                priceMap = currentState.priceMap.toMutableMap().apply {
                    this[id] = value
                }
            )
        }
    }

    fun getExtrasMap(itemId: String): Map<String, Int> {
        return _uiState.value.extrasMap[itemId] ?: emptyMap<String, Int>()
    }

    fun setExtrasQuantity(itemId: String, extrasId: String, value: Int) {
        _uiState.update { currentState ->
            val newExtrasMap = currentState.extrasMap.toMutableMap()
            val currentItemExtras = newExtrasMap[itemId]?.toMutableMap() ?: mutableMapOf()

            currentItemExtras[extrasId] = when (val current = currentItemExtras[extrasId]) {
                null, 0 -> 1 + value
                else -> (current + value).coerceAtLeast(0)
            }

            newExtrasMap[itemId] = currentItemExtras
            currentState.copy(extrasMap = newExtrasMap)
        }
    }
}
