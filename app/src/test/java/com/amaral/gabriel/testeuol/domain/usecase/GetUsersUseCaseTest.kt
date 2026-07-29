package com.amaral.gabriel.testeuol.domain.usecase

import com.amaral.gabriel.testeuol.domain.model.User
import com.amaral.gabriel.testeuol.domain.repository.UserRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GetUsersUseCaseTest {
    @Test
    fun `dado que o repositório possui clientes quando buscar então deve retornar sucesso`() = runBlocking {
        val expected = listOf(
            User(
                id = "1",
                name = "Cliente",
                status = "active",
                email = "cliente@email.com",
                phone = null,
                profileImage = null,
                profileLink = null
            )
        )
        val useCase = GetUsersUseCase(FakeRepository(result = expected))

        assertEquals(expected, useCase().getOrThrow())
    }

    @Test
    fun `dado que o repositório falha quando buscar então deve retornar falha`() = runBlocking {
        val useCase = GetUsersUseCase(
            FakeRepository(error = IllegalStateException("failure"))
        )

        assertTrue(useCase().isFailure)
    }

    private class FakeRepository(
        private val result: List<User> = emptyList(),
        private val error: Throwable? = null
    ) : UserRepository {
        override suspend fun getUsers(): List<User> {
            error?.let { throw it }
            return result
        }
    }
}
