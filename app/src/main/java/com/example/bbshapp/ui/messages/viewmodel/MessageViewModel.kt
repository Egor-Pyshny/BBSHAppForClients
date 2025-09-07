package com.example.bbshapp.ui.messages.viewmodel

import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.data.repository.firebase.FirebaseMessageRepository
import com.example.bbshapp.data.repository.firebase.FirebaseOrdersRepository
import com.example.bbshapp.domain.models.Message
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class MessageViewModel@Inject constructor(
    private val messageRepository: FirebaseMessageRepository,
): BaseViewModel() {
    private val _messages = MutableStateFlow<FirebaseResponse<List<Message>>?>(null)
    val messagesStatus: StateFlow<FirebaseResponse<List<Message>>?> = _messages

    private val _mark = MutableStateFlow<FirebaseResponse<Unit>?>(null)

    fun getMessages(userId: String) = baseRequest(
        _messages
    ) {
        messageRepository.getAllMessages(userId)
    }

    fun markMessagesAsRead(messages: List<Message>) = baseRequest(
        _mark
    ) {
        messageRepository.markMessagesAsRead(messages)
    }

    fun stopListeningMessages() {
        messageRepository.stopObservingOrders()
    }
}