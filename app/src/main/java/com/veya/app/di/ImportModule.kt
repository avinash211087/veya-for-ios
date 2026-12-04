package com.veya.app.di

import com.veya.app.data.importing.ImportStore
import com.veya.app.data.importing.RoomImportStore
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ImportModule {
    @Binds
    @Singleton
    abstract fun bindImportStore(impl: RoomImportStore): ImportStore
}
