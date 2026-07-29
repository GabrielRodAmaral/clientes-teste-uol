package com.amaral.gabriel.testeuol.presentation.websocket

import androidx.lifecycle.ViewModel
import com.amaral.gabriel.testeuol.domain.usecase.ConnectWebSocketUseCase
import com.amaral.gabriel.testeuol.domain.usecase.DisconnectWebSocketUseCase

class WebSocketViewModel(
    private val connectWebSocketUseCase: ConnectWebSocketUseCase,
    private val disconnectWebSocketUseCase: DisconnectWebSocketUseCase
) : ViewModel() {

    fun onAppStarted() {
        connectWebSocketUseCase()
    }

    fun onAppStopped() {
        disconnectWebSocketUseCase()
    }

    override fun onCleared() {
        disconnectWebSocketUseCase()
        super.onCleared()
    }

}
