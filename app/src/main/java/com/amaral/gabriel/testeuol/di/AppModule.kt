package com.amaral.gabriel.testeuol.di

import com.amaral.gabriel.testeuol.data.repository.UserRepositoryImpl
import com.amaral.gabriel.testeuol.data.repository.WebSocketRepositoryImpl
import com.amaral.gabriel.testeuol.domain.repository.UserRepository
import com.amaral.gabriel.testeuol.domain.repository.WebSocketRepository
import com.amaral.gabriel.testeuol.domain.usecase.GetUsersUseCase
import com.amaral.gabriel.testeuol.presentation.users.UsersViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    includes(networkModule)
    includes(viewModelModule)
    includes(repositoryModule)
    includes(useCaseModule)
}
