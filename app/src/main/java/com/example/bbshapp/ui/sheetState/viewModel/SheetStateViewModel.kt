package com.example.bbshapp.ui.sheetState.viewModel

import androidx.lifecycle.ViewModel
import com.example.bbshapp.ui.bucket.domain.BucketUiState
import com.example.bbshapp.ui.sheetState.domain.SheetState
import com.example.bbshapp.ui.sheetState.domain.SheetType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class SheetStateViewModel: ViewModel() {
    private val _uiState = MutableStateFlow<SheetState>(SheetState())
    val uiState: StateFlow<SheetState> = _uiState.asStateFlow()

    fun setSheet(value: SheetType) {
        _uiState.update { currentState ->
            currentState.copy(
                sheet = value
            )
        }
    }
}