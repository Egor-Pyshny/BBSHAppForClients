package com.example.bbshapp.data.repository.firebase

import android.util.Log
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Message
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.domain.repository.IMessageRepository
import com.example.bbshapp.utils.FirebaseResponse
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseMessageRepository@Inject constructor(): IMessageRepository {
    private var listenerRegistration: ListenerRegistration? = null

    override fun getAllMessages(userId: String): Flow<FirebaseResponse<List<Message>>> = callbackFlow {
        trySend(FirebaseResponse.Loading)
        listenerRegistration = Firebase.firestore.collection("messages")
            .whereEqualTo("userId", userId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(100)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("Message listener", "listen:error", error)
                    return@addSnapshotListener
                }
                val messages: MutableList<Message> = mutableListOf()
                snapshot!!.documents.mapNotNull { doc ->
                    val rawIsRead = doc.getBoolean("isRead")
                    val message = Message(
                        id = doc.id,
                        body = doc.getString("body") ?: "",
                        title = doc.getString("title") ?: "",
                        createdAt = doc.getTimestamp("createdAt") ?: Timestamp.now(),
                        isRead = rawIsRead ?: false,
                        userId = doc.getString("userId") ?: ""
                    )
                    messages += message
                }
                trySend(FirebaseResponse.Success(messages))
            }
        awaitClose { listenerRegistration!!.remove() }
    }.onStart {
        emit(FirebaseResponse.Loading)
    }.flowOn(Dispatchers.IO)

    override fun markMessagesAsRead(messages: List<Message>): Flow<FirebaseResponse<Unit>> = flow {
        emit(FirebaseResponse.Loading)
        Firebase.firestore.runBatch { batch ->
            messages.forEach { msg ->
                val messageRef = Firebase.firestore.collection("messages").document(msg.id)
                batch.update(messageRef, "isRead", true)
            }
        }.addOnCompleteListener {
            Log.d("MESSAGES", "Updated")
        }
    }.flowOn(Dispatchers.IO)

    override fun stopObservingOrders() {
        listenerRegistration?.remove()
    }
}