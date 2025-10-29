package com.example.bbshapp.ui.profile.viewmodel

import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.location_picker.domain.LocationPickerUiState
import com.example.bbshapp.ui.profile.domain.ProfileUiState
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel@Inject constructor(
    private val userRepository: IUserRepository,
    private val userPreferences: UserPreferences,
): BaseViewModel() {
    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private val _getUser = MutableStateFlow<FirebaseResponse<User?>>(
        FirebaseResponse.Loading
    )
    val getUser: StateFlow<FirebaseResponse<User?>> = _getUser

    private val _updateUser = MutableStateFlow<FirebaseResponse<Unit>>(
        FirebaseResponse.Loading
    )
    val updateUser: StateFlow<FirebaseResponse<Unit>> = _updateUser

    fun cleanUpdateRequest() {
        _updateUser.update {
            FirebaseResponse.Loading
        }
    }

    private val _updateUserFavourites = MutableStateFlow<FirebaseResponse<Unit>>(
        FirebaseResponse.Loading
    )

    fun getUser(id: String) = baseRequest(
        _getUser
    ) {
        userRepository.getUser(id)
    }

    fun isSignedIn(): Flow<Boolean> {
        return userPreferences.isLoggedIn()
    }

    suspend fun setIsLoggedIn(value: Boolean) {
        userPreferences.setIsLoggedIn(value)
    }

    fun getUserPhone(): Flow<String?> {
        return userPreferences.userPhone()
    }

    fun setIsSignedIn(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isSignedIn = value
            )
        }
    }

    fun setUser(value: User?) {
        _uiState.update { currentState ->
            currentState.copy(
                user = value
            )
        }
    }

    fun updateProfileInfo(id: String, name: String, surname: String) = baseRequest(
        _updateUser
    ) {
        userRepository.updateUserInfo(id, name, surname)
    }

    fun updateProfileFavourites(id: String, list: List<String>) = baseRequest(
        _updateUserFavourites
    ) {
        userRepository.updateUserFavourite(id, list)
    }
}