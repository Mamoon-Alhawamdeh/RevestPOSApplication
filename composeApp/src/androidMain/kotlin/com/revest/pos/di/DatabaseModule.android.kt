package com.revest.pos.di

import com.revest.pos.data.database.createDatabaseDriverFactory
import org.koin.dsl.module

actual val platformModule = module {
    single { createDatabaseDriverFactory(get()) }
}