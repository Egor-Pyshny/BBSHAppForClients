package com.example.bbshapp.ui.profile.viewmodel

import androidx.lifecycle.ViewModel
import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.domain.models.User
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.location_picker.domain.LocationPickerUiState
import com.example.bbshapp.ui.profile.domain.ProfileEditUiState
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

class ProfileEditViewModel: ViewModel() {
    private val _uiState = MutableStateFlow<ProfileEditUiState>(ProfileEditUiState())
    val uiState: StateFlow<ProfileEditUiState> = _uiState.asStateFlow()

    fun setName(value: String?) {
        _uiState.update { currentState ->
            currentState.copy(
                name = value
            )
        }
    }

    fun setSurname(value: String?) {
        _uiState.update { currentState ->
            currentState.copy(
                surname = value
            )
        }
    }
}