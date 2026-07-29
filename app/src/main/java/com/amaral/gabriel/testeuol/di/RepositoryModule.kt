package com.amaral.gabriel.testeuol.di

import com.amaral.gabriel.testeuol.data.repository.UserRepositoryImpl
import com.amaral.gabriel.testeuol.data.repository.WebSocketRepositoryImpl
import com.amaral.gabriel.testeuol.domain.repository.UserRepository
import com.amaral.gabriel.testeuol.domain.repository.WebSocketRepository
import org.koin.dsl.module

val repositoryModule = module {
    single<UserRepository> { UserRepositoryImpl(get()) }
    single<WebSocketRepository> { WebSocketRepositoryImpl(get()) }
}