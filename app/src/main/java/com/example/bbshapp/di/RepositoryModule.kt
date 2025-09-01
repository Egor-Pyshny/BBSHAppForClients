package com.example.bbshapp.di

import android.app.Application
import android.content.Context
import com.example.bbshapp.data.local.UserPreferences
import com.example.bbshapp.data.repository.firebase.FirebaseLocationsRepository
import com.example.bbshapp.data.repository.firebase.FirebaseMenuRepository
import com.example.bbshapp.data.repository.firebase.FirebaseMessageRepository
import com.example.bbshapp.data.repository.firebase.FirebaseOrdersRepository
import com.example.bbshapp.data.repository.firebase.FirebaseUserRepository
import com.example.bbshapp.domain.repository.ILocationsRepository
import com.example.bbshapp.domain.repository.IMenuRepository
import com.example.bbshapp.domain.repository.IMessageRepository
import com.example.bbshapp.domain.repository.IOrdersRepository
import com.example.bbshapp.domain.repository.IUserRepository
import com.example.bbshapp.ui.utils.WindowSizeProvider
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindLocationRepository(repo: FirebaseLocationsRepository): ILocationsRepository

    @Binds
    @Singleton
    abstract fun bindMenuRepository(repo: FirebaseMenuRepository): IMenuRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(repo: FirebaseUserRepository): IUserRepository

    @Binds
    @Singleton
    abstract fun bindOrdersRepository(repo: FirebaseOrdersRepository): IOrdersRepository

    @Binds
    @Singleton
    abstract fun bindMessageRepository(repo: FirebaseMessageRepository): IMessageRepository
}

@Module
@InstallIn(SingletonComponent::class)
object PreferencesModule {

    @Provides
    @Singleton
    fun provideContext(application: Application): Context {
        return application.applicationContext
    }

    @Provides
    @Singleton
    fun provideUserPreferences(context: Context): UserPreferences {
        return UserPreferences(context)
    }
}
