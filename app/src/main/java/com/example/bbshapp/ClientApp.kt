package com.example.bbshapp

import android.app.Application
import android.content.Context
import androidx.datastore.core.DataStore
import com.google.firebase.FirebaseApp
import com.yandex.mapkit.MapKitFactory
import dagger.hilt.android.HiltAndroidApp
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.preferencesDataStore

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "data_store")

@HiltAndroidApp
class ClientApp : Application() {
    override fun onCreate() {
        super.onCreate()
        FirebaseApp.initializeApp(this)
        MapKitFactory.setApiKey("6ebd23ed-0da6-4f63-9c91-64219dae1e0f")
        MapKitFactory.setLocale("ru_RU")
        MapKitFactory.initialize(this)
    }
}