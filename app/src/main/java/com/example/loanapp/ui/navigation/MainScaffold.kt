package com.example.loanapp.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.loanapp.ui.screens.home.HomeScreen
import com.example.loanapp.ui.screens.payments.PaymentsScreen
import com.example.loanapp.ui.screens.profile.ProfileScreen
import com.example.loanapp.ui.theme.Ink
import com.example.loanapp.ui.theme.TextDisabled
import com.example.loanapp.ui.theme.Yellow
import com.example.loanapp.viewmodel.LoanViewModel
import com.example.loanapp.viewmodel.OnboardingViewModel

sealed class BottomTab(val route: String, val label: String) {
    object Home : BottomTab("tab_home", "Inicio")
    object Payments : BottomTab("tab_payments", "Pagos")
    object Profile : BottomTab("tab_profile", "Perfil")
}

private val bottomTabs = listOf(BottomTab.Home, BottomTab.Payments, BottomTab.Profile)

@Composable
fun MainScaffold(
    rootNavController: NavHostController,
    viewModel: LoanViewModel,
    onboardingViewModel: OnboardingViewModel
) {
    val tabNavController = rememberNavController()

    Scaffold(
        containerColor = Ink,
        bottomBar = {
            val backStackEntry by tabNavController.currentBackStackEntryAsState()
            val currentRoute = backStackEntry?.destination?.route

            NavigationBar(containerColor = Ink, tonalElevation = 0.dp) {
                bottomTabs.forEach { tab ->
                    val selected = currentRoute == tab.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            tabNavController.navigate(tab.route) {
                                popUpTo(tabNavController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = when (tab) {
                                    BottomTab.Home -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
                                    BottomTab.Payments -> if (selected) Icons.Filled.Payments else Icons.Outlined.Payments
                                    BottomTab.Profile -> if (selected) Icons.Filled.AccountCircle else Icons.Outlined.AccountCircle
                                },
                                contentDescription = tab.label
                            )
                        },
                        label = { Text(tab.label, style = MaterialTheme.typography.labelMedium) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Yellow,
                            selectedTextColor = Yellow,
                            unselectedIconColor = TextDisabled,
                            unselectedTextColor = TextDisabled,
                            indicatorColor = Color.Transparent
                        )
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = tabNavController,
            startDestination = BottomTab.Home.route,
            modifier = Modifier.padding(bottom = padding.calculateBottomPadding())
        ) {
            composable(BottomTab.Home.route) {
                HomeScreen(
                    viewModel = viewModel,
                    onNavigateToSimulator = { rootNavController.navigate(Screen.Simulator.route) },
                    onNavigateToDetail = { rootNavController.navigate(Screen.LoanDetail.route) },
                    onNavigateToPayments = {
                        tabNavController.navigate(BottomTab.Payments.route) {
                            popUpTo(tabNavController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }
            composable(BottomTab.Payments.route) {
                PaymentsScreen(viewModel = viewModel)
            }
            composable(BottomTab.Profile.route) {
                ProfileScreen(
                    viewModel = viewModel,
                    onLoggedOut = {
                        onboardingViewModel.reset()
                        rootNavController.navigate(Screen.Phone.route) { popUpTo(0) { inclusive = true } }
                    }
                )
            }
        }
    }
}
