package com.example.bbshapp.data.repository.firebase

import android.util.Log
import com.example.bbshapp.domain.models.DishType
import com.example.bbshapp.domain.models.Extras
import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.MeasurementUnit
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.Sauce
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.utils.FirebaseResponse
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FirebaseUserRepository@Inject constructor(): IUserRepository {

    override fun signIn(phone: String, id: String): Flow<FirebaseResponse<User>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val querySnapshot = Firebase.firestore.collection("users")
                .whereEqualTo("phone", phone)
                .limit(1)
                .get()
                .await()

            val user = if (querySnapshot.isEmpty) {
                val newUserRef = Firebase.firestore
                    .collection("users")
                    .document(id)
                val newUser = User(
                    phone = phone,
                    name = "Имя"
                )
                newUserRef.set(newUser).await()
                newUser
            } else {
                querySnapshot.documents[0].toObject(User::class.java)!!.copy(
                    id = querySnapshot.documents[0].id
                )
            }
            emit(FirebaseResponse.Success(user))
        } catch (e: Exception) {
            emit(FirebaseResponse.Failure(code = 400, errorMessage = e.message ?: ""))
        }
    }

    override fun getUser(id: String): Flow<FirebaseResponse<User?>> = callbackFlow {
        trySend(FirebaseResponse.Loading)
        val listener = Firebase.firestore.collection("users")
            .document(id)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(FirebaseResponse.Failure(code = -1, errorMessage = error.message ?: "Unknown error"))
                    return@addSnapshotListener
                }

                if (snapshot != null && snapshot.exists()) {
                    val user = snapshot.toObject(User::class.java)
                    trySend(FirebaseResponse.Success(user))
                } else {
                    trySend(FirebaseResponse.Failure(code = 404, errorMessage = "Not found"))
                }
            }

        awaitClose { listener.remove() }
    }.onStart {
        emit(FirebaseResponse.Loading)
    }

    override fun updateUserInfo(id: String, name: String, surname: String): Flow<FirebaseResponse<Unit>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val userRef = Firebase.firestore.collection("users").document(id)
            userRef.update(
                mapOf(
                    "name" to name,
                    "surname" to surname,
                )
            ).await()
            emit(FirebaseResponse.Success(Unit))
        } catch (e: Exception) {
            emit(FirebaseResponse.Failure(
                errorMessage = e.message.toString(),
                code = 500,
            ))
        }
    }

    override fun updateUserFavourite(id: String, list: List<String>): Flow<FirebaseResponse<Unit>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val userRef = Firebase.firestore.collection("users").document(id)
            userRef.update(
                mapOf(
                    "favourites" to list,
                )
            ).await()
            emit(FirebaseResponse.Success(Unit))
        } catch (e: Exception) {
            emit(FirebaseResponse.Failure(
                errorMessage = e.message.toString(),
                code = 500,
            ))
        }
    }
}