package com.home.app.feature.electricitybill.di

import com.home.app.feature.electricitybill.data.repository.BillRepository
import com.home.app.feature.electricitybill.data.repository.BillRepositoryImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class BillModule {
    @Binds
    @Singleton
    abstract fun bindBillRepository(
        billRepositoryImpl: BillRepositoryImpl
    ): BillRepository
}
