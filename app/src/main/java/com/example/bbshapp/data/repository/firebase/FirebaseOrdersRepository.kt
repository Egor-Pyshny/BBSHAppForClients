package com.example.bbshapp.data.repository.firebase

import android.util.Log
import com.example.bbshapp.domain.models.DishType
import com.example.bbshapp.domain.models.Extras
import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.models.OrderStatus
import com.example.bbshapp.domain.models.Sauce
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IOrdersRepository
import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import com.example.bbshapp.utils.FirebaseResponse
import com.example.bbshapp.utils.firebaseExceptionHandler
import com.example.bbshapp.utils.toKotlinxJsonElement
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore
import com.google.gson.Gson
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.encodeToJsonElement
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import javax.inject.Inject

class FirebaseOrdersRepository @Inject constructor(): IOrdersRepository {
    private var listenerRegistration: ListenerRegistration? = null

    override fun makeOrder(order: Order): Flow<FirebaseResponse<Unit>> = flow {
        emit(FirebaseResponse.Loading)
        try {
            val orderId = generateNextOrderId()
            val docRef = Firebase.firestore
                .collection("locations")
                .document(order.locationId)
                .collection("orders")
                .add(order.copy(
                    orderNumber = orderId
                ))
                .await()
            emit(FirebaseResponse.Success(Unit))
        } catch (e: Exception) {
            emit(firebaseExceptionHandler(e))
        }
    }

    suspend fun generateNextOrderId(): Long {
        val db = Firebase.firestore
        val counterRef = db
            .collection("counters")
            .document("ordersCounter")

        return db.runTransaction { transaction ->
            val snapshot = transaction.get(counterRef)
            val current = snapshot.getLong("nextId") ?: 1L
            val next = current + 1

            transaction.update(counterRef, "nextId", next)

            current
        }.await()
    }

    override fun getOrdersByUser(userId: String, locationId: String): Flow<FirebaseResponse<List<Order>>> = callbackFlow {
        trySend(FirebaseResponse.Loading)
        listenerRegistration = Firebase.firestore
            .collection("locations")
            .document(locationId)
            .collection("orders")
            .whereEqualTo("userId", userId)
//            .orderBy("updatedTime", Query.Direction.DESCENDING)
            .limit(30)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("Orders listener", "listen:error", error)
                    return@addSnapshotListener
                }
                val orders: MutableList<Order> = emptyList<Order>().toMutableList()
                snapshot!!.documents.mapNotNull { doc ->
                    val order = deserializeOrderFromFirestore(doc)
                    if (order != null) {
                        orders += order
                    }
                }
                trySend(FirebaseResponse.Success(orders))
            }
        awaitClose { listenerRegistration!!.remove() }
    }.onStart {
        emit(FirebaseResponse.Loading)
    }.flowOn(Dispatchers.IO)

    override fun stopObservingOrders() {
        listenerRegistration?.remove()
    }
}


fun deserializeOrderFromFirestore(documentSnapshot: DocumentSnapshot): Order? {
    if (!documentSnapshot.exists()) {
        return null
    }

    val appSerializersModule = SerializersModule {
        polymorphic(MenuItem::class) {
            subclass(Shawarma::class, Shawarma.serializer())
            subclass(Snack::class, Snack.serializer())
            subclass(Extras::class, Extras.serializer())
            subclass(Sauce::class, Sauce.serializer())
        }
    }
    val jsonConfigured = Json {
        serializersModule = appSerializersModule
        ignoreUnknownKeys = true
        prettyPrint = true
        classDiscriminator = "type"
    }

    val dataMap = documentSnapshot.data ?: return null
    val jsonElement = dataMap.toKotlinxJsonElement()
    val patchedDishes = (jsonElement.jsonObject["dishes"] as JsonArray).map {
        if (it is JsonObject) {
            val dish = it["dish"]
            if (dish is JsonObject && dish["type"] == null && dish["dishType"] != null) {
                val extras = dish["extras"]
                val sauces = dish["sauces"]

                var updatedDish = JsonObject(dish + ("type" to dish["dishType"]!!))

                if (extras != null) {
                    val updatedExtras = (extras as JsonArray).map {
                        val item = (it as JsonObject)["item"] as JsonObject
                        val patchedItem = JsonObject(
                            item + ("type" to item["dishType"]!!)
                        )
                        JsonObject(
                            it + ("item" to patchedItem)
                        )
                    }
                    updatedDish = JsonObject(updatedDish + ("extras" to JsonArray(updatedExtras)))
                }
                if (sauces != null) {
                    val updatedSauces = (sauces as JsonArray).map {
                        val item = (it as JsonObject)["item"] as JsonObject
                        val patchedItem = JsonObject(
                            item + ("type" to item["dishType"]!!)
                        )
                        JsonObject(
                            it + ("type" to patchedItem)
                        )
                    }
                    updatedDish = JsonObject(updatedDish + ("sauces" to JsonArray(updatedSauces)))
                }
                JsonObject(it + ("dish" to updatedDish))
            } else {
                it
            }
        } else {
            it
        }
    }
    val patchedJson = JsonObject(
        (jsonElement as JsonObject) + ("dishes" to JsonArray(patchedDishes))
    )
    val order = jsonConfigured.decodeFromJsonElement(
        Order.serializer(),
        patchedJson
    )
    val dishes = patchedDishes.map {
        jsonConfigured.decodeFromJsonElement(
            DishWithQuantity.serializer(),
            it
        )
    }
    return order.copy(
        dishes = dishes
    )
}