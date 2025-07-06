package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Banner
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface IBannersRepository {
    fun getAllBanners(): Flow<FirebaseResponse<List<Banner>>>
}