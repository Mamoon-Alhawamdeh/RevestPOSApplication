package com.revest.pos.di

import com.revest.pos.data.database.createDatabase
import com.revest.pos.data.repositories.OrderRepositoryImpl
import com.revest.pos.domain.repositories.OrderRepository
import com.revest.pos.data.network.createMockHttpClient
import com.revest.pos.data.network.SyncService
import com.revest.pos.ui.viewmodels.POSViewModel
import org.koin.dsl.module

expect val platformModule: org.koin.core.module.Module

val databaseModule = module {
    includes(platformModule)
    single { createDatabase(get()) }
    single<OrderRepository> { OrderRepositoryImpl(get()) }
    single { createMockHttpClient() }
    single { SyncService(get()) }
    single { POSViewModel(get(), get()) }
}