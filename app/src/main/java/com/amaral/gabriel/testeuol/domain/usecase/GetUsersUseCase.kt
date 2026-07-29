package com.amaral.gabriel.testeuol.domain.usecase

import com.amaral.gabriel.testeuol.domain.model.User
import com.amaral.gabriel.testeuol.domain.repository.UserRepository

class GetUsersUseCase(
    private val repository: UserRepository
) {
    suspend operator fun invoke(): Result<List<User>> = runCatching {
        repository.getUsers()
    }
}
