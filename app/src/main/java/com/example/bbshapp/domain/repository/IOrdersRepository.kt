package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface IOrdersRepository {
    fun makeOrder(order: Order): Flow<FirebaseResponse<Unit>>
}