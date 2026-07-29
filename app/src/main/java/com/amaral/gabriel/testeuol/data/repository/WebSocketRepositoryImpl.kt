package com.amaral.gabriel.testeuol.data.repository

import android.util.Log
import com.amaral.gabriel.testeuol.domain.repository.WebSocketRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.min

private const val WEB_SOCKET_URL = "wss://ws.postman-echo.com/raw"
private const val HELLO_MESSAGE = "hello"
private const val HEARTBEAT_INTERVAL_MS = 30_000L
private const val INITIAL_RETRY_MS = 1_000L
private const val MAX_RETRY_MS = 30_000L
private const val MAX_RETRY_EXPONENT = 5
private const val NORMAL_CLOSURE = 1000

class WebSocketRepositoryImpl(
    private val client: OkHttpClient,
    private val webSocketUrl: String = WEB_SOCKET_URL,
    private val heartbeatIntervalMs: Long = HEARTBEAT_INTERVAL_MS,
    private val initialRetryMs: Long = INITIAL_RETRY_MS,
    private val maxRetryMs: Long = MAX_RETRY_MS,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : WebSocketRepository {
    private var scope = newScope()
    private var webSocket: WebSocket? = null
    private var heartbeatJob: Job? = null
    private var retryAttempt = 0
    private val shouldBeConnected = AtomicBoolean(false)

    @Synchronized
    override fun connect() {
        if (!shouldBeConnected.compareAndSet(false, true)) return
        if (!scope.isActive) scope = newScope()
        openSocket()
    }

    @Synchronized
    override fun disconnect() {
        shouldBeConnected.set(false)
        heartbeatJob?.cancel()
        heartbeatJob = null
        webSocket?.close(NORMAL_CLOSURE, "Aplicativo em segundo plano")
        webSocket = null
        scope.cancel()
    }

    private fun openSocket() {
        if (!shouldBeConnected.get()) return
        val request = Request.Builder().url(webSocketUrl).build()
        webSocket = client.newWebSocket(request, listener)
    }

    private val listener = object : WebSocketListener() {
        override fun onOpen(webSocket: WebSocket, response: Response) {
            retryAttempt = 0
            heartbeatJob?.cancel()
            heartbeatJob = scope.launch {
                while (isActive && shouldBeConnected.get()) {
                    if (!webSocket.send(HELLO_MESSAGE)) break
                    delay(heartbeatIntervalMs)
                }
            }
        }

        override fun onMessage(webSocket: WebSocket, text: String) {
            Log.d("WebSocket", text)
        }

        override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
            this@WebSocketRepositoryImpl.webSocket = null
            heartbeatJob?.cancel()
            scheduleReconnect()
        }

        override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
            this@WebSocketRepositoryImpl.webSocket = null
            heartbeatJob?.cancel()
            scheduleReconnect()
        }
    }

    private fun scheduleReconnect() {
        if (!shouldBeConnected.get() || !scope.isActive) return
        val delayMs = min(
            initialRetryMs * (1L shl retryAttempt.coerceAtMost(MAX_RETRY_EXPONENT)),
            maxRetryMs
        )
        retryAttempt++
        scope.launch {
            delay(delayMs)
            openSocket()
        }
    }

    private fun newScope() = CoroutineScope(SupervisorJob() + dispatcher)

}
