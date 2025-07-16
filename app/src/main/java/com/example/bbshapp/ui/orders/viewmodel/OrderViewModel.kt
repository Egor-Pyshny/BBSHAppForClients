package com.example.bbshapp.ui.orders.viewmodel

import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.data.repository.firebase.FirebaseOrdersRepository
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class OrderViewModel@Inject constructor(
    private val orderRepository: FirebaseOrdersRepository,
): BaseViewModel() {
    private val _orders = MutableStateFlow<FirebaseResponse<List<Order>>?>(null)
    val ordersStatus: StateFlow<FirebaseResponse<List<Order>>?> = _orders

    fun getOrders(userId: String, locationId: String) = baseRequest(
        _orders
    ) {
        orderRepository.getOrdersByUser(userId, locationId)
    }

    fun stopListeningOrders() {
        orderRepository.stopObservingOrders()
    }
}