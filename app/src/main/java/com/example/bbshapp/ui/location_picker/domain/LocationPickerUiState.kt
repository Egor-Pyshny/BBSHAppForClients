package com.example.bbshapp.ui.location_picker.domain

import com.example.bbshapp.domain.models.Location

data class LocationPickerUiState(
    val selectedLocation: Location? = null,
    val pendingLocation: Boolean = false,
    val showPermissionDeniedDialog: Boolean = false,
    val showLocationIsNullDialog: Boolean = false,
)
