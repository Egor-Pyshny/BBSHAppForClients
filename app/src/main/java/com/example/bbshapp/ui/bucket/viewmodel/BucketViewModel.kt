package com.example.bbshapp.ui.bucket.viewmodel

import androidx.lifecycle.viewModelScope
import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.data.repository.firebase.FirebaseOrdersRepository
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.ui.bucket.domain.BucketUiState
import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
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
class BucketViewModel@Inject constructor(
    private val userPreferences: UserPreferences,
    private val orderRepository: FirebaseOrdersRepository,
): BaseViewModel() {
    private val _uiState = MutableStateFlow<BucketUiState>(BucketUiState())
    val bucket: StateFlow<BucketUiState> = _uiState.asStateFlow()

    private val _makeOrder = MutableStateFlow<FirebaseResponse<Unit>?>(null)
    val makeOrderStatus: StateFlow<FirebaseResponse<Unit>?> = _makeOrder

    init {
        runBlocking {
            viewModelScope.launch {
                userPreferences.userBucket()
                    .collect { bucketItems ->
                        _uiState.value = BucketUiState(bucketItems)
                    }
            }
        }
    }

    fun makeOrder(order: Order) = baseRequest(
        _makeOrder
    ) {
        orderRepository.makeOrder(order)
    }

    fun addDish(dish: MenuItem, quantity: Int = 1, price: SizePrice = SizePrice(0, 0f),) {
        _uiState.update { currentState ->
            val updatedList = emptyList<DishWithQuantity>().toMutableList()
            var added = false
            for (item in currentState.dishes) {
                var addItem: DishWithQuantity? = null
                if (dish::class == item.dish::class) {
                    if (dish is Shawarma && item.dish is Shawarma) {
                        if (
                            dish.id == item.dish.id &&
                            dish.sizes[0].price == item.dish.sizes[0].price &&
                            dish.extras.size == item.dish.extras.size &&
                            dish.extras.all { item.dish.extras.contains(it) }
                        ) {
                            addItem = item.copy( quantity = Math.min(item.quantity + quantity, 99))
                            added = true
                        }
                    } else if (
                        dish is Snack &&
                        dish.sizes[0].price == item.dish.sizes[0].price &&
                        dish.id == item.dish.id
                    ){
                        addItem = item.copy( quantity = Math.min(item.quantity + quantity, 99))
                        added = true
                    } else if (dish.id == item.dish.id){
                        addItem = item.copy( quantity = Math.min(item.quantity + quantity, 99))
                        added = true
                    }
                }
                if (addItem != null) {
                    if (addItem.quantity > 0)
                        updatedList += addItem
                } else {
                    if (item.quantity > 0)
                        updatedList += item
                }
            }
            if (!added)
                updatedList += DishWithQuantity(
                    dish = dish,
                    quantity = quantity,
                    price = price,
                    itemId = dish.id
                )
            currentState.copy(
                dishes = updatedList
            )
        }
        viewModelScope.launch {
            userPreferences.setUserBucket(_uiState.value.dishes)
        }
    }

    fun changeCount(value: Int, dishWithQuantity: DishWithQuantity) {
        _uiState.update { currentState ->
            val updatedList = currentState.dishes.map { item ->
                if (item.dish.id == dishWithQuantity.dish.id) {
                    item.add(value)
                } else {
                    item
                }
            }
            currentState.copy(
                dishes = updatedList.filter { it.quantity > 0 }
            )
        }
        viewModelScope.launch {
            userPreferences.setUserBucket(_uiState.value.dishes)
        }
    }

    fun clearBucket() {
        _uiState.update { currentState ->
            currentState.copy(
                dishes = emptyList()
            )
        }
        viewModelScope.launch {
            userPreferences.setUserBucket(_uiState.value.dishes)
        }
    }

    fun setName(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                name = value
            )
        }
    }

    fun setDishes(value: List<DishWithQuantity>) {
        _uiState.update { currentState ->
            currentState.copy(
                dishes = value
            )
        }
    }

    fun setPhone(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                phone = value
            )
        }
    }

    fun setTime(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                time = value
            )
        }
    }

    fun setPayment(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                payment = value
            )
        }
    }

    fun setComment(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                comment = value
            )
        }
    }

    fun findItem(id: String): Int? {
        val item = bucket.value.dishes.find {
            it.dish.id == id
        }
        val index =
            if (item != null)
                bucket.value.dishes.indexOf(item)
            else
                null
        return index
    }

    fun clearOrderStatus() {
        _makeOrder.value = null
    }
}
