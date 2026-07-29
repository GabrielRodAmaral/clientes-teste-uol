package com.amaral.gabriel.testeuol.presentation.navigation

import kotlinx.serialization.Serializable

@Serializable
object UsersRoute

@Serializable
data class ProfileLinkRoute(
    val userName: String,
    val url: String
)

@Serializable
data class ProfileImageRoute(
    val userName: String,
    val url: String
)