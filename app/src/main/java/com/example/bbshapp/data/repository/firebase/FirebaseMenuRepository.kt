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
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.utils.FirebaseResponse
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore
import com.google.firebase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await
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
                val shawarmas: MutableList<Shawarma> = mutableListOf()
                val snacks: MutableList<Snack> = mutableListOf()
                val extras: MutableList<Extras> = mutableListOf()
                val sauces: MutableList<Sauce> = mutableListOf()
                snapshot!!.documents.mapNotNull { doc ->
                    val type =
                        try {
                            doc.getString("type")?.let {
                                DishType.valueOf(it)
                            }
                        } catch (e: IllegalArgumentException) {
                            null
                        }
                    when (type) {
                        DishType.SHAWARMA -> {
                            val dish = doc.toObject(Shawarma::class.java)
                            val sizesMap = doc.get("sizes") as? ArrayList<HashMap<String,Long>> ?: emptyList()
                            val sizes = sizesMap.map {
                                SizePrice(
                                    price = (it["price"] ?: 0L).toFloat(),
                                    weight = (it["weight"] ?: 0L).toInt()
                                )
                            }
                            var imageUrl = loadedImages[dish!!.imageUrl]
                            if (imageUrl == null) {
                                imageUrl = runBlocking {
                                    Firebase.storage.getReferenceFromUrl(dish.imageUrl)
                                        .downloadUrl.await().toString()
                                }
                                loadedImages[dish.imageUrl] = imageUrl
                            }

                            shawarmas += dish.copy(sizes = sizes, imageUrl = imageUrl)
                        }
                        DishType.SNACK -> {
                            val dish = doc.toObject(Snack::class.java)
                            val sizesMap = doc.get("sizes") as? ArrayList<HashMap<String,Long>> ?: emptyList()
                            val sizes = sizesMap.map {
                                SizePrice(
                                    price = (it["price"] ?: 0L).toFloat(),
                                    weight = (it["weight"] ?: 0L).toInt()
                                )
                            }
                            var imageUrl = loadedImages[dish!!.imageUrl]
                            if (imageUrl == null) {
                                imageUrl = runBlocking {
                                    Firebase.storage.getReferenceFromUrl(dish.imageUrl)
                                        .downloadUrl.await().toString()
                                }
                                loadedImages[dish.imageUrl] = imageUrl
                            }

                            snacks += dish!!.copy(sizes = sizes, imageUrl = imageUrl)
                        }
                        DishType.DRINK -> {

                        }
                        DishType.SAUCE -> {
                            val dish = doc.toObject(Sauce::class.java)
                            val price = doc.get("price") as? Long ?: 0L
                            val sizes = listOf(
                                SizePrice(
                                    price = price.toFloat(),
                                    weight = 50
                                )
                            )
                            var imageUrl = loadedImages[dish!!.imageUrl]
                            if (imageUrl == null) {
                                imageUrl = runBlocking {
                                    Firebase.storage.getReferenceFromUrl(dish.imageUrl)
                                        .downloadUrl.await().toString()
                                }
                                loadedImages[dish.imageUrl] = imageUrl
                            }

                            sauces += dish!!.copy(sizes = sizes, imageUrl = imageUrl)
                        }
                        DishType.EXTRAS -> {
                            val dish = doc.toObject(Extras::class.java)
                            val price = doc.get("price") as? Long ?: 0L
                            val sizes = listOf(
                                SizePrice(
                                    price = price.toFloat(),
                                    weight = 50
                                )
                            )
                            var imageUrl = loadedImages[dish!!.imageUrl]
                            if (imageUrl == null) {
                                imageUrl = runBlocking {
                                    Firebase.storage.getReferenceFromUrl(dish.imageUrl)
                                        .downloadUrl.await().toString()
                                }
                                loadedImages[dish.imageUrl] = imageUrl
                            }

                            extras += dish!!.copy(sizes = sizes, imageUrl = imageUrl)
                        }
                        null -> {}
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