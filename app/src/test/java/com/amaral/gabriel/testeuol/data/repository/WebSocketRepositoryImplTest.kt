package com.amaral.gabriel.testeuol.data.repository

import okhttp3.OkHttpClient
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit

class WebSocketRepositoryImplTest {
    private lateinit var server: MockWebServer
    private lateinit var client: OkHttpClient
    private var repository: WebSocketRepositoryImpl? = null

    @Before
    fun prepararCenário() {
        server = MockWebServer()
        client = OkHttpClient()
    }

    @After
    fun limparCenário() {
        repository?.disconnect()
        client.connectionPool.evictAll()
        server.shutdown()
        client.dispatcher.executorService.shutdown()
    }

    @Test
    fun `dado que o websocket está conectado quando passar o intervalo então deve enviar hello periodicamente`() {
        val messages = Collections.synchronizedList(mutableListOf<String>())
        val messagesLatch = CountDownLatch(2)
        server.enqueue(
            MockResponse().withWebSocketUpgrade(
                object : WebSocketListener() {
                    override fun onMessage(webSocket: WebSocket, text: String) {
                        messages += text
                        messagesLatch.countDown()
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                        webSocket.close(code, reason)
                    }
                }
            )
        )
        server.start()
        repository = repository(heartbeatIntervalMs = 30)

        repository?.connect()

        assertTrue(messagesLatch.await(2, TimeUnit.SECONDS))
        assertEquals(listOf("hello", "hello"), messages.take(2))
    }

    @Test
    fun `dado que ocorre uma falha na conexão quando o tempo de espera terminar então deve reconectar e enviar hello`() {
        val helloLatch = CountDownLatch(1)
        server.enqueue(MockResponse().setResponseCode(503))
        server.enqueue(
            MockResponse().withWebSocketUpgrade(
                object : WebSocketListener() {
                    override fun onMessage(webSocket: WebSocket, text: String) {
                        if (text == "hello") helloLatch.countDown()
                    }

                    override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                        webSocket.close(code, reason)
                    }
                }
            )
        )
        server.start()
        repository = repository(
            heartbeatIntervalMs = 1_000,
            initialRetryMs = 20,
            maxRetryMs = 20
        )

        repository?.connect()

        assertTrue(helloLatch.await(2, TimeUnit.SECONDS))
        assertEquals(2, server.requestCount)
    }

    private fun repository(
        heartbeatIntervalMs: Long,
        initialRetryMs: Long = 20,
        maxRetryMs: Long = 20
    ) = WebSocketRepositoryImpl(
        client = client,
        webSocketUrl = server.url("/").toString().replaceFirst("http", "ws"),
        heartbeatIntervalMs = heartbeatIntervalMs,
        initialRetryMs = initialRetryMs,
        maxRetryMs = maxRetryMs
    )
}
