// File: app/src/main/java/com/ebanking/bear/ui/navigation/BearNavGraph.kt
@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.ebanking.bear.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ebanking.bear.ui.components.BearAsset
import com.ebanking.bear.ui.components.BearAsset2
import com.ebanking.bear.ui.components.BearKitIcon
import com.ebanking.bear.ui.components.BearKitIcon2
import com.ebanking.bear.ui.screens.AccountScreen
import com.ebanking.bear.ui.screens.AuthScreen
import com.ebanking.bear.ui.screens.BearPayScreen
import com.ebanking.bear.ui.screens.DashboardScreen
import com.ebanking.bear.ui.screens.TransferScreen
import com.ebanking.bear.ui.state.BearBankViewModel
import com.ebanking.bear.ui.state.BearUiEvent
import com.ebanking.bear.ui.state.SessionState
import com.example.R
import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute

@Serializable
data object DashboardRoute

@Serializable
data object AccountRoute

@Serializable
data object TransferRoute

@Serializable
data object BearPayRoute

@Composable
fun BearNavGraph(
    viewModel: BearBankViewModel,
    navController: NavHostController = rememberNavController()
) {
    val sessionState by viewModel.sessionState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val motionScheme = MaterialTheme.motionScheme
    val backStackEntry by navController.currentBackStackEntryAsState()

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is BearUiEvent.ShowSnackbar -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    when (sessionState) {
        SessionState.Checking -> {
            SessionBootSplash()
        }

        is SessionState.LoggedOut,
        is SessionState.LoggedIn -> {
            val isLoggedIn = sessionState is SessionState.LoggedIn

            LaunchedEffect(isLoggedIn) {
                if (isLoggedIn) {
                    navController.navigate(DashboardRoute) {
                        popUpTo(AuthRoute) { inclusive = true }
                        launchSingleTop = true
                    }
                } else {
                    navController.navigate(AuthRoute) {
                        popUpTo(0) { inclusive = true }
                        launchSingleTop = true
                    }
                }
            }

            val bottomNavBar: @Composable () -> Unit = {
                val currentDestination = backStackEntry?.destination
                val isDashboardSelected = currentDestination?.hasRoute<DashboardRoute>() == true
                val isAccountSelected = currentDestination?.hasRoute<AccountRoute>() == true

                BearBottomNavigationBar(
                    isDashboardSelected = isDashboardSelected,
                    isAccountSelected = isAccountSelected,
                    onSelectDashboard = {
                        if (!isDashboardSelected) {
                            navController.navigate(DashboardRoute) {
                                popUpTo(DashboardRoute) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    onSelectAccount = {
                        if (!isAccountSelected) {
                            navController.navigate(AccountRoute) {
                                popUpTo(DashboardRoute) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }

            NavHost(
                navController = navController,
                startDestination = if (isLoggedIn) DashboardRoute else AuthRoute,
                enterTransition = {
                    fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInHorizontally(motionScheme.defaultSpatialSpec()) { it / 6 }
                },
                exitTransition = {
                    fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutHorizontally(motionScheme.fastSpatialSpec()) { -it / 8 }
                },
                popEnterTransition = {
                    fadeIn(motionScheme.defaultEffectsSpec()) +
                        slideInHorizontally(motionScheme.defaultSpatialSpec()) { -it / 6 }
                },
                popExitTransition = {
                    fadeOut(motionScheme.fastEffectsSpec()) +
                        slideOutHorizontally(motionScheme.fastSpatialSpec()) { it / 6 }
                }
            ) {
                composable<AuthRoute> {
                    AuthScreen(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState
                    )
                }

                composable<DashboardRoute> {
                    DashboardScreen(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        onNavigateToTransfer = {
                            viewModel.resetTransferForm()
                            navController.navigate(TransferRoute) {
                                launchSingleTop = true
                            }
                        },
                        onNavigateToBearPay = {
                            viewModel.resetBearPayForm()
                            navController.navigate(BearPayRoute) {
                                launchSingleTop = true
                            }
                        },
                        bottomBar = bottomNavBar
                    )
                }

                composable<AccountRoute> {
                    AccountScreen(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        bottomBar = bottomNavBar
                    )
                }

                composable<TransferRoute> {
                    TransferScreen(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }

                composable<BearPayRoute> {
                    BearPayScreen(
                        viewModel = viewModel,
                        snackbarHostState = snackbarHostState,
                        onNavigateBack = {
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun BearBottomNavigationBar(
    isDashboardSelected: Boolean,
    isAccountSelected: Boolean,
    onSelectDashboard: () -> Unit,
    onSelectAccount: () -> Unit
) {
    val colorScheme = MaterialTheme.colorScheme
    NavigationBar(
        containerColor = colorScheme.surfaceContainerLow,
        tonalElevation = 4.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        NavigationBarItem(
            selected = isDashboardSelected,
            onClick = onSelectDashboard,
            icon = {
                BearKitIcon2(
                    asset = BearAsset2.NAV_HOME,
                    contentDescription = "Beranda",
                    size = 28.dp,
                    shape = RoundedCornerShape(8.dp)
                )
            },
            label = {
                Text(
                    text = "Beranda",
                    style = MaterialTheme.typography.labelMedium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = colorScheme.secondaryContainer,
                selectedTextColor = colorScheme.primary,
                unselectedTextColor = colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_dashboard")
        )
        NavigationBarItem(
            selected = isAccountSelected,
            onClick = onSelectAccount,
            icon = {
                BearKitIcon2(
                    asset = BearAsset2.NAV_ACCOUNT,
                    contentDescription = "Akun",
                    size = 28.dp,
                    shape = CircleShape
                )
            },
            label = {
                Text(
                    text = "Akun",
                    style = MaterialTheme.typography.labelMedium
                )
            },
            colors = NavigationBarItemDefaults.colors(
                indicatorColor = colorScheme.secondaryContainer,
                selectedTextColor = colorScheme.primary,
                unselectedTextColor = colorScheme.onSurfaceVariant
            ),
            modifier = Modifier.testTag("nav_tab_account")
        )
    }
}

@Composable
private fun SessionBootSplash(modifier: Modifier = Modifier) {
    val colorScheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Surface(
                shape = CircleShape,
                shadowElevation = 6.dp,
                border = BorderStroke(2.dp, colorScheme.secondary.copy(alpha = 0.7f)),
                modifier = Modifier.size(84.dp)
            ) {
                BearKitIcon(
                    asset = BearAsset.BEAR_AVATAR,
                    contentDescription = stringResource(id = R.string.app_name),
                    size = 84.dp,
                    shape = CircleShape
                )
            }
            Text(
                text = stringResource(id = R.string.app_name),
                style = MaterialTheme.typography.headlineMedium,
                color = colorScheme.onBackground
            )
            ContainedLoadingIndicator()
        }
    }
}
