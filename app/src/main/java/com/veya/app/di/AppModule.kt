package com.veya.app.di

import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

/**
 * Root Hilt module. Phase 1 has no bindings yet — Room, DataStore, etc. arrive in Phase 2.
 */
@Module
@InstallIn(SingletonComponent::class)
object AppModule
