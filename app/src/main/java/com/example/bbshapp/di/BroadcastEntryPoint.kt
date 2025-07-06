package com.example.bbshapp.di

import com.example.bbshapp.ui.utils.ApplicationState
import com.example.bbshapp.ui.utils.WindowSizeProvider
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@EntryPoint
@InstallIn(SingletonComponent::class)
interface BroadcastEntryPoint {
    fun windowSizeProvider(): WindowSizeProvider
    fun appState(): ApplicationState
}