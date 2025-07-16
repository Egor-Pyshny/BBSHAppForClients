package com.example.bbshapp.data.repository.firebase

import android.util.Log
import com.example.bbshapp.domain.models.DishType
import com.example.bbshapp.domain.models.Extras
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.MenuItem
import com.example.bbshapp.domain.models.Order
import com.example.bbshapp.domain.models.Sauce
import com.example.bbshapp.domain.models.Shawarma
import com.example.bbshapp.domain.models.SizePrice
import com.example.bbshapp.domain.models.Snack
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.ui.bucket.domain.DishWithQuantity
import com.example.bbshapp.utils.FirebaseResponse
import com.example.bbshapp.utils.toKotlinxJsonElement
import com.google.firebase.Firebase
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.PolymorphicSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.modules.SerializersModule
import kotlinx.serialization.modules.polymorphic
import javax.inject.Inject

class FirebaseMenuRepository@Inject constructor(): IMenuRepository {
    private var loadedImages: MutableMap<String, String> = emptyMap<String, String>().toMutableMap()

    override fun getMenu(): Flow<FirebaseResponse<Menu>> = callbackFlow {
        trySend(FirebaseResponse.Loading)
        val listener = Firebase.firestore.collection("menu")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    Log.w("Menu listener", "listen:error", error)
                    return@addSnapshotListener
                }
                
                // Launch coroutine to handle async operations
                val allDishes: MutableList<MenuItem> = mutableListOf()
                val shawarmas: MutableList<Shawarma> = mutableListOf()
                val snacks: MutableList<Snack> = mutableListOf()
                val extras: MutableList<Extras> = mutableListOf()
                val sauces: MutableList<Sauce> = mutableListOf()
                snapshot!!.documents.mapNotNull { doc ->
                    val dish = deserializeDish(doc)
                    allDishes += dish!!
                }
                allDishes.map { dish ->
                    var imageUrl = loadedImages[dish.imageUrl]
                    if (imageUrl == null) {
                        imageUrl = runBlocking {
                            Firebase.storage.getReferenceFromUrl(dish.imageUrl)
                                .downloadUrl.await().toString()
                        }
                        loadedImages[dish.imageUrl] = imageUrl
                    }
                    when (dish) {
                        is Shawarma -> {
                            shawarmas += dish.copy(
                                imageUrl = imageUrl
                            )
                        }
                        is Snack -> {
                            snacks += dish.copy(
                                imageUrl = imageUrl
                            )
                        }
                        is Sauce -> {
                            sauces += dish.copy(
                                imageUrl = imageUrl
                            )
                        }
                        is Extras -> {
                            extras += dish.copy(
                                imageUrl = imageUrl
                            )
                        }
                        else -> {}
                    }
                }

                val sortedShawarmas = shawarmas.sortedByDescending { it.tags.new }
                trySend(FirebaseResponse.Success(Menu(
                    shawarmas = sortedShawarmas,
                    snacks = snacks,
                    sauces = sauces,
                    extras = extras,
                )))
            }
        awaitClose { listener.remove() }
    }.onStart {
        emit(FirebaseResponse.Loading)
    }.flowOn(Dispatchers.IO)
}


fun deserializeDish(documentSnapshot: DocumentSnapshot): MenuItem? {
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
    dataMap["id"] = documentSnapshot.id

    val jsonElement = dataMap.toKotlinxJsonElement()

    val dish = jsonConfigured.decodeFromJsonElement(
        PolymorphicSerializer(MenuItem::class),
        jsonElement
    )
    return dish
}