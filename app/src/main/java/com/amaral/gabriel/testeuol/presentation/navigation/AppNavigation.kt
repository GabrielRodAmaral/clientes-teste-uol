package com.amaral.gabriel.testeuol.presentation.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.LifecycleStartEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.amaral.gabriel.testeuol.presentation.detail.ImageScreen
import com.amaral.gabriel.testeuol.presentation.detail.ProfileWebViewScreen
import com.amaral.gabriel.testeuol.presentation.users.UsersScreen
import com.amaral.gabriel.testeuol.presentation.users.UsersViewModel
import com.amaral.gabriel.testeuol.presentation.websocket.WebSocketViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val webSocketViewModel = koinViewModel<WebSocketViewModel>()

    LifecycleStartEffect(webSocketViewModel) {
        webSocketViewModel.onAppStarted()
        onStopOrDispose {
            webSocketViewModel.onAppStopped()
        }
    }

    AppNavGraph(navController = navController)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppNavGraph(
    navController: NavHostController
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destination = backStackEntry?.destination
    val isUsersRoute = destination?.hasRoute<UsersRoute>() == true
    val title = when {
        destination?.hasRoute<ProfileLinkRoute>() == true ->
            backStackEntry?.toRoute<ProfileLinkRoute>()?.userName.orEmpty()

        destination?.hasRoute<ProfileImageRoute>() == true ->
            backStackEntry?.toRoute<ProfileImageRoute>()?.userName.orEmpty()

        else -> "Clientes"
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = title,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                navigationIcon = {
                    if (!isUsersRoute) {
                        TextButton(onClick = { navController.popBackStack() }) {
                            Text("Voltar")
                        }
                    }
                }
            )
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = UsersRoute,
            modifier = Modifier.padding(padding)
        ) {
            composable<UsersRoute> {
                val viewModel = koinViewModel<UsersViewModel>()
                val usersState by viewModel.uiState.collectAsStateWithLifecycle()

                UsersScreen(
                    state = usersState,
                    onRetry = viewModel::loadUsers,
                    onOpenProfile = { user ->
                        user.profileLink?.let { url ->
                            navController.navigate(ProfileLinkRoute(user.name, url))
                        }
                    },
                    onOpenImage = { user ->
                        user.profileImage?.let { url ->
                            navController.navigate(ProfileImageRoute(user.name, url))
                        }
                    }
                )
            }

            composable<ProfileLinkRoute> { entry ->
                val route = entry.toRoute<ProfileLinkRoute>()
                ProfileWebViewScreen(url = route.url)
            }

            composable<ProfileImageRoute> { entry ->
                val route = entry.toRoute<ProfileImageRoute>()
                ImageScreen(
                    imageUrl = route.url,
                    userName = route.userName
                )
            }
        }
    }
}
