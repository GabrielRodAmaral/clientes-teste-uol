package com.amaral.gabriel.testeuol.data.repository

import com.amaral.gabriel.testeuol.data.remote.UserApi
import com.amaral.gabriel.testeuol.data.remote.dto.CustomersResponseDto
import com.amaral.gabriel.testeuol.data.remote.dto.UserDto
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class UserRepositoryImplTest {
    @Test
    fun `dado que a api retorna clientes quando buscar então deve convertê-los para o domínio`() =
        runTest {
            val api = FakeUserApi(
                CustomersResponseDto(
                    customers = listOf(
                        UserDto(
                            id = "1",
                            name = "Cliente",
                            status = "active",
                            email = "cliente@email.com",
                            phone = "+55 11 99999-9999",
                            profileImage = null,
                            profileLink = null
                        )
                    )
                )
            )

            val result = UserRepositoryImpl(api).getUsers()

            assertEquals(1, result.size)
            assertEquals("1", result.single().id)
            assertEquals("Cliente", result.single().name)
            assertEquals("+55 11 99999-9999", result.single().phone)
        }

    @Test
    fun `dado que a resposta não possui clientes quando buscar então deve retornar uma lista vazia`() =
        runTest {
            val repository = UserRepositoryImpl(
                FakeUserApi(CustomersResponseDto(customers = null))
            )

            val result = repository.getUsers()

            assertTrue(result.isEmpty())
        }

    private class FakeUserApi(
        private val response: CustomersResponseDto
    ) : UserApi {
        override suspend fun getUsers(): CustomersResponseDto = response
    }
}
