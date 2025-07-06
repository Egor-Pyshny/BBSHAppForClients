package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface ILocationsRepository {
    fun getAllLocations(): Flow<FirebaseResponse<List<Location>>>
}