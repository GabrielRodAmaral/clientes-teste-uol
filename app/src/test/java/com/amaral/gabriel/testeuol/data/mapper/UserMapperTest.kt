package com.amaral.gabriel.testeuol.data.mapper

import com.amaral.gabriel.testeuol.data.remote.dto.UserDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class UserMapperTest {
    @Test
    fun `dado que o cliente está completo quando mapear então deve preservar todos os campos`() {
        val result = UserDto(
            id = "123",
            name = "Cliente",
            status = "active",
            email = "cliente@email.com",
            phone = "+55 11 99999-9999",
            profileImage = "https://image.test/photo.jpg",
            profileLink = "https://profile.test"
        ).toDomain()

        assertEquals("123", result.id)
        assertEquals("Cliente", result.name)
        assertEquals("active", result.status)
        assertEquals("cliente@email.com", result.email)
        assertEquals("+55 11 99999-9999", result.phone)
        assertEquals("https://image.test/photo.jpg", result.profileImage)
        assertEquals("https://profile.test", result.profileLink)
    }

    @Test
    fun `dado qualquer endereço de imagem quando mapear então deve preservar o valor recebido`() {
        val imageUrl = "https://cdn.example.com/users/avatar.webp?size=large&version=2"
        val result = userDto(imageUrl = imageUrl).toDomain()

        assertEquals(imageUrl, result.profileImage)
    }

    @Test
    fun `dado que existem campos ausentes quando mapear então deve manter o domínio seguro`() {
        val result = UserDto(
            id = null,
            name = null,
            status = null,
            email = null,
            phone = null,
            profileImage = null,
            profileLink = null
        ).toDomain()

        assertEquals("Não informado", result.id)
        assertEquals("Não informado", result.name)
        assertEquals("Não informado", result.status)
        assertEquals("Não informado", result.email)
        assertNull(result.phone)
        assertNull(result.profileImage)
        assertNull(result.profileLink)
    }

    private fun userDto(imageUrl: String) = UserDto(
        id = "123",
        name = "Cliente",
        status = "active",
        email = "cliente@email.com",
        phone = null,
        profileImage = imageUrl,
        profileLink = null
    )
}
