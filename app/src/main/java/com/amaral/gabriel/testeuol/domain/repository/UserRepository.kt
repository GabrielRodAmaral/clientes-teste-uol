package com.amaral.gabriel.testeuol.domain.repository

import com.amaral.gabriel.testeuol.domain.model.User

interface UserRepository {

    suspend fun getUsers(): List<User>

}