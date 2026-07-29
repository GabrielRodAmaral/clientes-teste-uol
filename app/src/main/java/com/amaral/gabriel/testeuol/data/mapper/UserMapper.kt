package com.amaral.gabriel.testeuol.data.mapper

import com.amaral.gabriel.testeuol.data.remote.dto.UserDto
import com.amaral.gabriel.testeuol.domain.model.User

private const val NOT_INFORMED = "Não informado"

fun UserDto.toDomain(): User = User(
    id = id.nonBlankOrFallback(),
    name = name.nonBlankOrFallback(),
    status = status.nonBlankOrFallback(),
    email = email.nonBlankOrFallback(),
    phone = phone?.takeIf(String::isNotBlank),
    profileImage = profileImage?.takeIf(String::isNotBlank),
    profileLink = profileLink?.takeIf(String::isNotBlank)
)

private fun String?.nonBlankOrFallback(): String =
    this?.takeIf(String::isNotBlank) ?: NOT_INFORMED
