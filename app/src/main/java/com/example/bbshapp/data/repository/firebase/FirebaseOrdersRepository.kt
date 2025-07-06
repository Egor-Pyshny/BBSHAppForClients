package com.example.bbshapp.data.repository.firebase

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IOrdersRepository
import com.example.bbshapp.utils.FirebaseResponse
import com.example.bbshapp.utils.firebaseExceptionHandler
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseOrdersRepository @Inject constructor(): IOrdersRepository {

    override fun makeOrder(order: Order): Flow<FirebaseResponse<Unit>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val docRef = Firebase.firestore
                .collection("locations")
                .document(order.locationId)
                .collection("orders")
                .add(order)
                .await()
            emit(FirebaseResponse.Success(Unit))
        } catch (e: Exception) {
            emit(firebaseExceptionHandler(e))
        }
    }

}