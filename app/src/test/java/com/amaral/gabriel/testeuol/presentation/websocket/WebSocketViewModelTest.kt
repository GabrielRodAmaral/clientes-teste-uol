package com.amaral.gabriel.testeuol.presentation.websocket

import com.amaral.gabriel.testeuol.domain.repository.WebSocketRepository
import com.amaral.gabriel.testeuol.domain.usecase.ConnectWebSocketUseCase
import com.amaral.gabriel.testeuol.domain.usecase.DisconnectWebSocketUseCase
import org.junit.Assert.assertEquals
import org.junit.Test

class WebSocketViewModelTest {
    @Test
    fun `dado que a primeira interface iniciou quando notificar o viewmodel então deve conectar pelo usecase`() {
        val repository = FakeWebSocketRepository()
        val viewModel = viewModel(repository)

        viewModel.onAppStarted()

        assertEquals(1, repository.connectCalls)
        assertEquals(0, repository.disconnectCalls)
    }

    @Test
    fun `dado que o aplicativo parou quando notificar o viewmodel então deve desconectar pelo usecase`() {
        val repository = FakeWebSocketRepository()
        val viewModel = viewModel(repository)

        viewModel.onAppStopped()

        assertEquals(0, repository.connectCalls)
        assertEquals(1, repository.disconnectCalls)
    }

    private fun viewModel(repository: WebSocketRepository) = WebSocketViewModel(
        connectWebSocketUseCase = ConnectWebSocketUseCase(repository),
        disconnectWebSocketUseCase = DisconnectWebSocketUseCase(repository)
    )

    private class FakeWebSocketRepository : WebSocketRepository {
        var connectCalls = 0
            private set
        var disconnectCalls = 0
            private set

        override fun connect() {
            connectCalls++
        }

        override fun disconnect() {
            disconnectCalls++
        }
    }
}
