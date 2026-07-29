package com.amaral.gabriel.testeuol.presentation.common

import org.junit.Assert.assertEquals
import org.junit.Test

class ResilientAsyncImageTest {
    @Test
    fun `dado endereço de qualquer provedor quando gerar candidatos então deve preservar o endereço original`() {
        val imageUrl = "https://cdn.example.com/users/avatar.webp?size=large"

        val result = buildImageUrlCandidates(
            imageUrl = imageUrl,
            serviceUrl = "https://service.example.com/api/users.json"
        )

        assertEquals(listOf(imageUrl), result)
    }

    @Test
    fun `dado arquivo do github quando gerar candidatos então deve manter seu caminho relativo ao serviço`() {
        val result = buildImageUrlCandidates(
            imageUrl = "https://github.com/owner/old/blob/main/photos/user-avatar.jpg?raw=true",
            serviceUrl = "https://raw.githubusercontent.com/owner/current/main/users.json"
        )

        assertEquals(
            listOf(
                "https://raw.githubusercontent.com/owner/current/main/photos/user-avatar.jpg",
                "https://raw.githubusercontent.com/owner/current/main/photos/user-avatar.jpeg"
            ),
            result
        )
    }

    @Test
    fun `dado arquivo jpeg quando gerar candidatos então deve tentar também a extensão jpg`() {
        val result = buildImageUrlCandidates(
            imageUrl = "https://raw.githubusercontent.com/owner/old/main/photos/profile.jpeg",
            serviceUrl = "https://raw.githubusercontent.com/owner/current/main/users.json"
        )

        assertEquals(
            listOf(
                "https://raw.githubusercontent.com/owner/current/main/photos/profile.jpeg",
                "https://raw.githubusercontent.com/owner/current/main/photos/profile.jpg"
            ),
            result
        )
    }
}
