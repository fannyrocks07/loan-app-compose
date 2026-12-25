package com.example.loanapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.loanapp.ui.screens.detail.LoanDetailScreen
import com.example.loanapp.ui.screens.onboarding.BiometricScreen
import com.example.loanapp.ui.screens.onboarding.IneCaptureScreen
import com.example.loanapp.ui.screens.onboarding.OtpScreen
import com.example.loanapp.ui.screens.onboarding.PersonalDataScreen
import com.example.loanapp.ui.screens.onboarding.PhoneScreen
import com.example.loanapp.ui.screens.simulator.SimulatorScreen
import com.example.loanapp.viewmodel.LoanViewModel
import com.example.loanapp.viewmodel.OnboardingViewModel

sealed class Screen(val route: String) {
    // Onboarding
    object Phone : Screen("onboarding_phone")
    object Otp : Screen("onboarding_otp")
    object IneCapture : Screen("onboarding_ine")
    object Biometric : Screen("onboarding_biometric")
    object PersonalData : Screen("onboarding_personal_data")

    // App
    object Main : Screen("main")
    object Simulator : Screen("simulator")
    object LoanDetail : Screen("loan_detail")
}

@Composable
fun LoanAppNavGraph(
    navController: NavHostController = rememberNavController()
) {
    // ViewModels compartidos por todo el grafo (sobreviven a la navegación)
    val loanViewModel: LoanViewModel = viewModel()
    val onboardingViewModel: OnboardingViewModel = viewModel()

    NavHost(navController = navController, startDestination = Screen.Phone.route) {

        // ---------- Onboarding ----------
        composable(Screen.Phone.route) {
            PhoneScreen(
                viewModel = onboardingViewModel,
                onCodeSent = { navController.navigate(Screen.Otp.route) }
            )
        }
        composable(Screen.Otp.route) {
            OtpScreen(
                viewModel = onboardingViewModel,
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.navigate(Screen.IneCapture.route) {
                        // Ya verificado: no debe poder regresar al teléfono/OTP
                        popUpTo(Screen.Phone.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.IneCapture.route) {
            IneCaptureScreen(
                viewModel = onboardingViewModel,
                onBack = { navController.popBackStack() },
                onProcessed = { navController.navigate(Screen.Biometric.route) }
            )
        }
        composable(Screen.Biometric.route) {
            BiometricScreen(
                viewModel = onboardingViewModel,
                onBack = { navController.popBackStack() },
                onVerified = {
                    navController.navigate(Screen.PersonalData.route) {
                        // Biometría aprobada: no debe poder regresar a repetirla
                        popUpTo(Screen.Biometric.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.PersonalData.route) {
            PersonalDataScreen(
                viewModel = onboardingViewModel,
                onBack = { navController.popBackStack() },
                onCompleted = { phone, data ->
                    loanViewModel.startSession(phone, data)
                    navController.navigate(Screen.Main.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        // ---------- App ----------
        composable(Screen.Main.route) {
            MainScaffold(
                rootNavController = navController,
                viewModel = loanViewModel,
                onboardingViewModel = onboardingViewModel
            )
        }
        composable(Screen.Simulator.route) {
            SimulatorScreen(
                viewModel = loanViewModel,
                onBack = { navController.popBackStack() },
                onApplicationResolved = {
                    navController.popBackStack(Screen.Main.route, inclusive = false)
                }
            )
        }
        composable(Screen.LoanDetail.route) {
            LoanDetailScreen(viewModel = loanViewModel, onBack = { navController.popBackStack() })
        }
    }
}
