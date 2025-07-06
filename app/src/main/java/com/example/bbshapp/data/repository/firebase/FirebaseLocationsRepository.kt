package com.example.bbshapp.data.repository.firebase

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.repository.ILocationsRepository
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

class FirebaseLocationsRepository @Inject constructor(): ILocationsRepository {

    override fun getAllLocations(): Flow<FirebaseResponse<List<Location>>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val snapshot = Firebase.firestore.collection("locations").get().await()
            val result = snapshot.toObjects(Location::class.java)
            emit(FirebaseResponse.Success(result))
        } catch (e: Exception) {
            emit(firebaseExceptionHandler(e))
        }
    }

}