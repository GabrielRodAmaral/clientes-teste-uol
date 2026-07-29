package com.amaral.gabriel.testeuol.presentation.users

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.amaral.gabriel.testeuol.domain.usecase.GetUsersUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.IOException

class UsersViewModel(
    private val getUsersUseCase: GetUsersUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow<UsersUiState>(UsersUiState.Loading)
    val uiState: StateFlow<UsersUiState> = _uiState.asStateFlow()

    init {
        fetchUsers()
    }

    fun loadUsers() {
        if (_uiState.value is UsersUiState.Loading) return
        fetchUsers()
    }

    private fun fetchUsers() {
        _uiState.value = UsersUiState.Loading
        viewModelScope.launch {
            getUsersUseCase()
                .onSuccess { users -> _uiState.value = UsersUiState.Success(users) }
                .onFailure { error ->
                    _uiState.value = UsersUiState.Error(error.toUserMessage())
                }
        }
    }

    private fun Throwable.toUserMessage(): String = when (this) {
        is IOException -> "Não foi possível conectar. Verifique sua internet e tente novamente."
        else -> "Não foi possível carregar os clientes. Tente novamente."
    }
}
