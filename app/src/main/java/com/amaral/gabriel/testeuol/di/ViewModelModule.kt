package com.amaral.gabriel.testeuol.di

import com.amaral.gabriel.testeuol.presentation.websocket.WebSocketViewModel
import com.amaral.gabriel.testeuol.presentation.users.UsersViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val viewModelModule = module {
    viewModelOf(::UsersViewModel)
    viewModelOf(::WebSocketViewModel)
}
