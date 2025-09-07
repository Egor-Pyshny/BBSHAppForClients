package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Message
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface IMessageRepository {
    fun getAllMessages(userId: String): Flow<FirebaseResponse<List<Message>>>
    fun markMessagesAsRead(messages: List<Message>): Flow<FirebaseResponse<Unit>>
    fun stopObservingOrders()
}