package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface IMenuRepository {
    fun getMenu(): Flow<FirebaseResponse<Menu>>
}