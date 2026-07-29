package com.amaral.gabriel.testeuol.data.remote.dto

data class CustomersResponseDto(
    val customers: List<UserDto>?
)

data class UserDto(
    val id: String?,
    val name: String?,
    val status: String?,
    val email: String?,
    val phone: String?,
    val profileImage: String?,
    val profileLink: String?
)
