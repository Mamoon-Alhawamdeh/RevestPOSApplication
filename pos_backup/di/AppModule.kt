package com.revest.pos.di

import com.revest.pos.data.database.DatabaseDriverFactory
import com.revest.pos.data.datasources.LocalProductDataSource
import com.revest.pos.data.datasources.LocalCartDataSource
import com.revest.pos.data.datasources.LocalOrderDataSource
import com.revest.pos.data.datasources.RemoteProductDataSource
import com.revest.pos.data.repositories.ProductRepositoryImpl
import com.revest.pos.data.repositories.CartRepositoryImpl
import com.revest.pos.data.repositories.OrderRepositoryImpl
import com.revest.pos.data.repositories.SyncRepositoryImpl
import com.revest.pos.domain.repositories.ProductRepository
import com.revest.pos.domain.repositories.CartRepository
import com.revest.pos.domain.repositories.OrderRepository
import com.revest.pos.domain.repositories.SyncRepository
import com.revest.pos.presentation.viewmodels.ProductListViewModel
import com.revest.pos.presentation.viewmodels.CartViewModel
import com.revest.pos.presentation.viewmodels.OrderListViewModel
import com.revest.pos.database.POSDatabase
import io.ktor.client.HttpClient
import io.ktor.client.engine.mock.MockEngine
import io.ktor.client.engine.mock.respond
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.headersOf
import org.koin.dsl.module

val appModule = module {
    // Database - For now, create a stub since we don't have the actual implementation
    single<POSDatabase> {
        // This is a temporary placeholder - we would need actual platform-specific implementations
        throw NotImplementedError("Database not implemented yet")
    }

    // HTTP Client for testing
    single {
        HttpClient(MockEngine) {
            engine {
                addHandler { request ->
                    respond(
                        content = "[]",
                        status = HttpStatusCode.OK,
                        headers = headersOf(HttpHeaders.ContentType, "application/json")
                    )
                }
            }
        }
    }

    // Data Sources - Comment out until database is ready
    // single { LocalProductDataSource(get()) }
    // single { LocalCartDataSource(get()) }
    // single { LocalOrderDataSource(get()) }
    single { RemoteProductDataSource(get()) }

    // Repositories - Simplified implementations
    // single<ProductRepository> { ProductRepositoryImpl(get(), get()) }
    // single<CartRepository> { CartRepositoryImpl(get()) }
    // single<OrderRepository> { OrderRepositoryImpl(get()) }
    // single<SyncRepository> { SyncRepositoryImpl(get()) }

    // ViewModels - Comment out until dependencies are ready
    // single { ProductListViewModel(get()) }
    // single { CartViewModel(get()) }
    // single { OrderListViewModel(get()) }
}