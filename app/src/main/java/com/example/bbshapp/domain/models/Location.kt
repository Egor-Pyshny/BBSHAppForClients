package com.example.bbshapp.domain.models

import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.GeoPoint
import kotlinx.serialization.Serializable

data class Location(
    @DocumentId
    val id: String = "",
    val title: String = "",
    val address: GeoPoint = GeoPoint(0.0, 0.0),
)
