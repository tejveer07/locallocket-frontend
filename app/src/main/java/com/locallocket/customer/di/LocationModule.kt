package com.locallocket.customer.di

import android.content.Context
import com.locallocket.customer.data.local.LocationPreferences
import com.locallocket.customer.util.LocationManager
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object LocationModule {

    @Provides
    @Singleton
    fun provideLocationManager(
        @ApplicationContext context: Context
    ): LocationManager {
        return LocationManager(context)
    }

    @Provides
    @Singleton
    fun provideLocationPreferences(
        @ApplicationContext context: Context
    ): LocationPreferences {
        return LocationPreferences(context)
    }
}
