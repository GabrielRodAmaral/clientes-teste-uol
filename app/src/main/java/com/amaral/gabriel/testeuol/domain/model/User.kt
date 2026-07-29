package com.amaral.gabriel.testeuol.domain.model

data class User(
    val id: String,
    val name: String,
    val status: String,
    val email: String,
    val phone: String?,
    val profileImage: String?,
    val profileLink: String?
)
