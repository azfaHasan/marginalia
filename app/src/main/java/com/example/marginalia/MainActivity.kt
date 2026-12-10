package com.example.marginalia

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.marginalia.ui.auth.AuthViewModel
import com.example.marginalia.ui.auth.ForgotPasswordScreen
import com.example.marginalia.ui.auth.LoginScreen
import com.example.marginalia.ui.auth.RegisterScreen
import com.example.marginalia.ui.home.HomeScreen
import com.example.marginalia.ui.theme.MarginaliaTheme
import io.github.jan.supabase.auth.status.SessionStatus

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MarginaliaTheme {
                MarginaliaApp()
            }
        }
    }
}

private fun Context.toast(message: String, long: Boolean = false) =
    Toast.makeText(this, message, if (long) Toast.LENGTH_LONG else Toast.LENGTH_SHORT).show()

private fun NavHostController.navigateClearingStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun MarginaliaApp(
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val sessionStatus by authViewModel.sessionStatus.collectAsStateWithLifecycle(
        initialValue = SessionStatus.Initializing
    )
    val isLoggedIn = sessionStatus is SessionStatus.Authenticated

    NavHost(
        navController = navController,
        startDestination = NavDestination.Beranda
    ) {
        // 1. HALAMAN UTAMA (BERANDA + FOOTER NAVIGASI)
        composable(NavDestination.Beranda) {
            HomeScreen(
                isLoggedIn = isLoggedIn,
                onNavigateToRegister = {
                    authViewModel.clearError()
                    navController.navigate(NavDestination.Daftar) { launchSingleTop = true }
                },
                onNavigateToLogin = {
                    authViewModel.clearError()
                    navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                },
                onLogoutClick = {
                    authViewModel.logout()
                    context.toast("Berhasil keluar dari akun")
                }
            )
        }

        // 2. HALAMAN MASUK (LOGIN)
        composable(NavDestination.Masuk) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = {
                    navController.navigateClearingStack(NavDestination.Beranda)
                },
                onNavigateToRegister = {
                    authViewModel.clearError()
                    navController.navigate(NavDestination.Daftar) { launchSingleTop = true }
                },
                onForgotPasswordClick = {
                    authViewModel.resetForgotPasswordState()
                    navController.navigate(NavDestination.LupaKataSandi) { launchSingleTop = true }
                },
                onNavigateBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        // 3. HALAMAN DAFTAR (REGISTER)
        composable(NavDestination.Daftar) {
            RegisterScreen(
                viewModel = authViewModel,
                onRegisterSuccess = {
                    context.toast("Selamat datang di Marginalia!")
                    navController.navigateClearingStack(NavDestination.Beranda)
                },
                onNavigateToLogin = {
                    authViewModel.clearError()
                    if (!navController.popBackStack(NavDestination.Masuk, inclusive = false)) {
                        navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                    }
                },
                onNavigateBack = {
                    authViewModel.clearError()
                    navController.popBackStack()
                }
            )
        }

        // 4. HALAMAN LUPA KATA SANDI (OTP RESET PASSWORD)
        composable(NavDestination.LupaKataSandi) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onResetSuccess = {
                    context.toast("Kata sandi berhasil diperbarui!", long = true)
                    navController.navigateClearingStack(NavDestination.Beranda)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}