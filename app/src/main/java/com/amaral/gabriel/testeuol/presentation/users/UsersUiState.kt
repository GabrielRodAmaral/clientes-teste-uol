package com.amaral.gabriel.testeuol.presentation.users

import com.amaral.gabriel.testeuol.domain.model.User

sealed interface UsersUiState {
    data object Loading : UsersUiState
    data class Success(val users: List<User>) : UsersUiState
    data class Error(val message: String) : UsersUiState
}
