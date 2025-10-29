package com.example.bbshapp.domain.repository

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.utils.FirebaseResponse
import kotlinx.coroutines.flow.Flow

interface IUserRepository {
    fun signIn(phone: String, id: String): Flow<FirebaseResponse<User>>
    fun getUser(phone: String): Flow<FirebaseResponse<User?>>
    fun updateUserInfo(id: String, name: String, surname: String): Flow<FirebaseResponse<Unit>>
    fun updateUserFavourite(id: String, list: List<String>): Flow<FirebaseResponse<Unit>>
}