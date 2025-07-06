package com.example.bbshapp.ui.main.viewmodel

import com.example.bbshapp.domain.models.Location
import com.example.bbshapp.domain.models.Menu
import com.example.bbshapp.domain.repository.IBannersRepository
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.ui.location_picker.domain.LocationPickerUiState
import com.example.bbshapp.ui.main.domain.MenuUiState
import com.example.bbshapp.ui.utils.BaseViewModel
import com.example.bbshapp.utils.FirebaseResponse
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import javax.inject.Inject


@HiltViewModel
class MainScreenViewModel@Inject constructor(
//    private val bannersRepository: IBannersRepository,
    private val menuRepository: IMenuRepository,
):  BaseViewModel() {
    private val _uiState = MutableStateFlow<MenuUiState>(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    private val _menu = MutableStateFlow<FirebaseResponse<Menu>>(
        FirebaseResponse.Loading
    )
    val menu: StateFlow<FirebaseResponse<Menu>> = _menu

    fun getMenu() = baseRequest(
        _menu
    ) {
        menuRepository.getMenu()
    }

    fun setSelectedIndex(value: Int?) {
        _uiState.update { currentState ->
            currentState.copy(
                selectedNavBarItem = value
            )
        }
    }
}