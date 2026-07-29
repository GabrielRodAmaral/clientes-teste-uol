package com.amaral.gabriel.testeuol.di

import com.amaral.gabriel.testeuol.domain.usecase.ConnectWebSocketUseCase
import com.amaral.gabriel.testeuol.domain.usecase.DisconnectWebSocketUseCase
import com.amaral.gabriel.testeuol.domain.usecase.GetUsersUseCase
import org.koin.dsl.module

val useCaseModule = module {
    factory { GetUsersUseCase(get()) }
    factory { ConnectWebSocketUseCase(get()) }
    factory { DisconnectWebSocketUseCase(get()) }
}
