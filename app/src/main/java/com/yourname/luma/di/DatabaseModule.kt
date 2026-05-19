package com.yourname.luma.di

import android.content.Context
import androidx.room.Room
import com.yourname.luma.data.local.dao.EmergencyContactDao
import com.yourname.luma.data.local.database.LumaDatabase
import com.yourname.luma.data.repository.ContactRepositoryImpl
import com.yourname.luma.domain.repository.ContactRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): LumaDatabase =
        Room.databaseBuilder(
            context,
            LumaDatabase::class.java,
            "luma_database"
        ).build()

    @Provides
    @Singleton
    fun provideEmergencyContactDao(database: LumaDatabase): EmergencyContactDao =
        database.emergencyContactDao()

    @Provides
    @Singleton
    fun provideContactRepository(dao: EmergencyContactDao): ContactRepository =
        ContactRepositoryImpl(dao)
}
