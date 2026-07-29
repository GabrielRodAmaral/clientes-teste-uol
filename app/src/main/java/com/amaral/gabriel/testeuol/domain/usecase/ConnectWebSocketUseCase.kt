package com.amaral.gabriel.testeuol.domain.usecase

import com.amaral.gabriel.testeuol.domain.repository.WebSocketRepository

class ConnectWebSocketUseCase(
    private val repository: WebSocketRepository
) {
    operator fun invoke() = repository.connect()
}
