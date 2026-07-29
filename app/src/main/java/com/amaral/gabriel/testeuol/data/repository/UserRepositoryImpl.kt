package com.amaral.gabriel.testeuol.data.repository

import com.amaral.gabriel.testeuol.data.mapper.toDomain
import com.amaral.gabriel.testeuol.data.remote.UserApi
import com.amaral.gabriel.testeuol.domain.model.User
import com.amaral.gabriel.testeuol.domain.repository.UserRepository

class UserRepositoryImpl(
    private val api: UserApi
) : UserRepository {
    override suspend fun getUsers(): List<User> =
        api.getUsers().customers.orEmpty().map { it.toDomain() }
}
