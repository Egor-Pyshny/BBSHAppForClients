package com.example.bbshapp.ui.location_picker.viewmodel

import androidx.lifecycle.ViewModel
import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.ui.location_picker.domain.LocationPickerUiState
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject

@HiltViewModel
class LocationPickerViewModel @Inject constructor(
    private val locationsRepository: ILocationsRepository,
): BaseViewModel() {
    private val _uiState = MutableStateFlow<LocationPickerUiState>(LocationPickerUiState())
    val uiState: StateFlow<LocationPickerUiState> = _uiState.asStateFlow()

    private val _locations = MutableStateFlow<FirebaseResponse<List<Location>>>(
        FirebaseResponse.Loading
    )
    val locations: StateFlow<FirebaseResponse<List<Location>>> = _locations

    init {
        getLocations()
    }

    fun getLocations() = baseRequest(
        _locations
    ) {
        locationsRepository.getAllLocations()
    }

    fun setSelectedLocation(value: Location?) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedLocation = value
            )
        }
    }

    fun setPendingLocation(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                pendingLocation = value
            )
        }
    }

    fun setShowPermissionDeniedDialog(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                showPermissionDeniedDialog = value
            )
        }
    }

    fun setShowLocationIsNullDialog(value: Boolean) {
        _uiState.update { currentState ->
            currentState.copy(
                showLocationIsNullDialog = value
            )
        }
    }
}