package com.home.app.feature.grocery.di

import com.home.app.feature.grocery.data.repository.GroceryRepository
import com.home.app.feature.grocery.data.repository.GroceryRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class GroceryModule {
    @Binds
    @Singleton
    abstract fun bindGroceryRepository(
        groceryRepositoryImpl: GroceryRepositoryImpl
    ): GroceryRepository
}
