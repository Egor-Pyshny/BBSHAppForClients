package com.example.bbshapp.ui.authSheet.viewmodel

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.authSheet.domain.AuthSheetUiState
import com.example.bbshapp.ui.location_picker.domain.LocationPickerUiState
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
class AuthSheetViewModel@Inject constructor(
    private val userRepository: IUserRepository,
    private val userPreferences: UserPreferences,
): BaseViewModel() {
    private val _uiState = MutableStateFlow<AuthSheetUiState>(AuthSheetUiState())
    val uiState: StateFlow<AuthSheetUiState> = _uiState.asStateFlow()

    private val _signInUser = MutableStateFlow<FirebaseResponse<User>>(
        FirebaseResponse.Loading
    )
    val signInUser: StateFlow<FirebaseResponse<User>> = _signInUser

    fun signIn(phone: String, id: String) = baseRequest(
        _signInUser
    ) {
        userRepository.signIn(phone, id)
    }

    private val _getUser = MutableStateFlow<FirebaseResponse<User?>>(
        FirebaseResponse.Loading
    )
    val getUser: StateFlow<FirebaseResponse<User?>> = _getUser

    fun getUser(phone: String) = baseRequest(
        _getUser
    ) {
        userRepository.getUser(phone)
    }

    fun getUserPhone(): Flow<String?> {
        return userPreferences.userPhone()
    }

    fun isSignedIn(): Flow<Boolean> {
        return userPreferences.isLoggedIn()
    }

    suspend fun saveUserPhone(phone: String) {
        userPreferences.setUserPhone(phone)
        userPreferences.setIsLoggedIn(true)
    }

    fun setIsActive(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                isActive = value
            )
        }
    }

    fun setRemainingTime(value: Int) {
        _uiState.update { currentState ->
            currentState.copy(
                remainingTime = value
            )
        }
    }

    fun setPhone(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                phone = value
            )
        }
    }

    fun setCode(value: String) {
        _uiState.update { currentState ->
            currentState.copy(
                code = value
            )
        }
    }

    fun setActivity(value: Activity) {
        _uiState.update { currentState ->
            currentState.copy(
                activity = value
            )
        }
    }
}