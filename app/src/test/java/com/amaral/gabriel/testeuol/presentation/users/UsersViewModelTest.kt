package com.amaral.gabriel.testeuol.presentation.users

import com.amaral.gabriel.testeuol.domain.model.User
import com.amaral.gabriel.testeuol.domain.repository.UserRepository
import com.amaral.gabriel.testeuol.domain.usecase.GetUsersUseCase
import com.amaral.gabriel.testeuol.test.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException
import java.util.ArrayDeque

@OptIn(ExperimentalCoroutinesApi::class)
class UsersViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `dado que existem clientes disponíveis quando iniciar então deve apresentar o estado de sucesso`() =
        runTest(mainDispatcherRule.dispatcher) {
            val expected = listOf(user())
            val viewModel = viewModelWith(Result.success(expected))

            advanceUntilIdle()

            assertEquals(UsersUiState.Success(expected), viewModel.uiState.value)
        }

    @Test
    fun `dado que ocorre uma falha de internet quando iniciar então deve apresentar uma mensagem de conexão`() =
        runTest(mainDispatcherRule.dispatcher) {
            val viewModel = viewModelWith(Result.failure(IOException("sem internet")))

            advanceUntilIdle()

            val state = viewModel.uiState.value
            assertTrue(state is UsersUiState.Error)
            assertEquals(
                "Não foi possível conectar. Verifique sua internet e tente novamente.",
                (state as UsersUiState.Error).message
            )
        }

    @Test
    fun `dado que ocorre uma falha inicial quando recarregar então deve buscar novamente e apresentar sucesso`() =
        runTest(mainDispatcherRule.dispatcher) {
            val repository = SequencedRepository(
                listOf(
                    Result.failure(IOException("sem internet")),
                    Result.success(listOf(user()))
                )
            )
            val viewModel = UsersViewModel(GetUsersUseCase(repository))
            advanceUntilIdle()

            viewModel.loadUsers()
            advanceUntilIdle()

            assertTrue(viewModel.uiState.value is UsersUiState.Success)
            assertEquals(2, repository.callCount)
        }

    private fun viewModelWith(result: Result<List<User>>) =
        UsersViewModel(GetUsersUseCase(SequencedRepository(listOf(result))))

    private fun user() = User(
        id = "1",
        name = "Cliente",
        status = "active",
        email = "cliente@email.com",
        phone = null,
        profileImage = null,
        profileLink = null
    )

    private class SequencedRepository(
        results: List<Result<List<User>>>
    ) : UserRepository {
        private val results = ArrayDeque(results)
        var callCount: Int = 0
            private set

        override suspend fun getUsers(): List<User> {
            callCount++
            return results.removeFirst().getOrThrow()
        }
    }
}
