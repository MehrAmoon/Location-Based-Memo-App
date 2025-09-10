package com.sap.codelab.data.di

import android.content.Context
import com.sap.codelab.data.repository.GeofenceRepositoryImpl
import com.sap.codelab.data.service.LocationServiceImpl
import com.sap.codelab.data.service.NavigationIntentProvider
import com.sap.codelab.data.service.NotificationServiceImpl
import com.sap.codelab.data.service.PermissionManagerImpl
import com.sap.codelab.data.service.WorkSchedulerImpl
import com.sap.codelab.domain.repository.GeofenceRepository
import com.sap.codelab.domain.service.LocationService
import com.sap.codelab.domain.service.PermissionManager
import com.sap.codelab.domain.service.NotificationService
import com.sap.codelab.domain.service.WorkScheduler
import com.sap.codelab.presentation.navigation.AndroidNavigationIntentProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideGeofenceRepository(
        @ApplicationContext context: Context
    ): GeofenceRepository {
        return GeofenceRepositoryImpl(context)
    }

    @Provides
    @Singleton
    fun provideNavigationIntentProvider(
        @ApplicationContext context: Context
    ): NavigationIntentProvider {
        return AndroidNavigationIntentProvider(context)
    }

    @Provides
    @Singleton
    fun provideNotificationService(
        @ApplicationContext context: Context,
        navigationIntentProvider: NavigationIntentProvider
    ): NotificationService {
        return NotificationServiceImpl(context, navigationIntentProvider)
    }

    @Provides
    @Singleton
    fun provideWorkScheduler(
        @ApplicationContext context: Context
    ): WorkScheduler {
        return WorkSchedulerImpl(context)
    }

    @Provides
    @Singleton
    fun providePermissionManager(
        @ApplicationContext context: Context
    ): PermissionManager {
        return PermissionManagerImpl(context)
    }

    @Provides
    @Singleton
    fun provideLocationService(
        @ApplicationContext context: Context
    ): LocationService {
        return LocationServiceImpl(context)
    }
}