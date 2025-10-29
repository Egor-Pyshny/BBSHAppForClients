package com.example.bbshapp.ui.utils

import com.example.bbshapp.domain.models.Location
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApplicationState @Inject constructor() {
    @Volatile private var state: State = State()

    fun getState(): State {
        return state
    }

    fun setLocation(location: Location) {
        state.pickedLocation = location
    }
}

data class State (
    var pickedLocation: Location = Location(),
)