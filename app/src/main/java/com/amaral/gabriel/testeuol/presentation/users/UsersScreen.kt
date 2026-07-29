package com.amaral.gabriel.testeuol.presentation.users

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.amaral.gabriel.testeuol.domain.model.User
import com.amaral.gabriel.testeuol.presentation.common.ResilientAsyncImage

@Composable
fun UsersScreen(
    state: UsersUiState,
    onRetry: () -> Unit,
    onOpenProfile: (User) -> Unit,
    onOpenImage: (User) -> Unit,
    modifier: Modifier = Modifier
) {
    when (state) {
        UsersUiState.Loading -> LoadingContent(modifier)
        is UsersUiState.Error -> ErrorContent(state.message, onRetry, modifier)
        is UsersUiState.Success -> UsersContent(
            users = state.users,
            onOpenProfile = onOpenProfile,
            onOpenImage = onOpenImage,
            modifier = modifier
        )
    }
}

@Composable
private fun LoadingContent(modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit, modifier: Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .widthIn(max = 480.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Algo deu errado", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(12.dp))
            Text(message, style = MaterialTheme.typography.bodyLarge)
            Spacer(Modifier.height(24.dp))
            Button(onClick = onRetry) {
                Text("Tentar novamente")
            }
        }
    }
}

@Composable
private fun UsersContent(
    users: List<User>,
    onOpenProfile: (User) -> Unit,
    onOpenImage: (User) -> Unit,
    modifier: Modifier
) {
    if (users.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Nenhum cliente encontrado.")
        }
        return
    }

    BoxWithConstraints(modifier.fillMaxSize()) {
        val isCompact = maxWidth < 600.dp
        val horizontalPadding = if (isCompact) 12.dp else 24.dp
        val itemSpacing = if (isCompact) 12.dp else 16.dp
        val columns = if (isCompact) {
            GridCells.Fixed(1)
        } else {
            GridCells.Adaptive(minSize = 340.dp)
        }

        LazyVerticalGrid(
            columns = columns,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = 16.dp,
                end = horizontalPadding,
                bottom = 24.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
            verticalArrangement = Arrangement.spacedBy(itemSpacing)
        ) {
            items(users, key = { it.id }) { user ->
                UserCard(user, onOpenProfile, onOpenImage)
            }
        }
    }
}

@Composable
private fun UserCard(
    user: User,
    onOpenProfile: (User) -> Unit,
    onOpenImage: (User) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                ResilientAsyncImage(
                    imageUrl = user.profileImage,
                    contentDescription = "Foto de ${user.name}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                        .then(
                            if (user.profileImage != null) {
                                Modifier.clickable { onOpenImage(user) }
                            } else {
                                Modifier
                            }
                        )
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 16.dp)
                ) {
                    Text(
                        user.name,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(8.dp))
                    StatusBadge(user.status)
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider()
            Spacer(Modifier.height(16.dp))
            Field("E-mail", user.email)
            Field("ID", user.id)
            user.phone?.let { Field("Telefone", it) }
            user.profileImage?.let { Field("Imagem", it) }
            user.profileLink?.let { Field("Perfil", it) }

            if (user.profileImage != null || user.profileLink != null) {
                Spacer(Modifier.height(8.dp))
                UserActions(user, onOpenImage, onOpenProfile)
            }
        }
    }
}

@Composable
private fun UserActions(
    user: User,
    onOpenImage: (User) -> Unit,
    onOpenProfile: (User) -> Unit
) {
    BoxWithConstraints(Modifier.fillMaxWidth()) {
        if (maxWidth < 300.dp) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (user.profileImage != null) {
                    OutlinedButton(
                        onClick = { onOpenImage(user) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver foto")
                    }
                }
                if (user.profileLink != null) {
                    Button(
                        onClick = { onOpenProfile(user) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Abrir perfil")
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (user.profileImage != null) {
                    OutlinedButton(
                        onClick = { onOpenImage(user) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Ver foto", maxLines = 1)
                    }
                }
                if (user.profileLink != null) {
                    Button(
                        onClick = { onOpenProfile(user) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Abrir perfil", maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun Field(label: String, value: String) {
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    Text(
        text = value,
        style = MaterialTheme.typography.bodyMedium
    )
    Spacer(Modifier.height(10.dp))
}

@Composable
private fun StatusBadge(status: String) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            text = status,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
