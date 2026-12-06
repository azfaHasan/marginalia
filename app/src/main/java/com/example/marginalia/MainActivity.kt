package com.example.marginalia

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.marginalia.data.AuthRepository
import com.example.marginalia.data.SignUpResult
import com.example.marginalia.ui.auth.LoginScreen
import com.example.marginalia.ui.auth.RegisterScreen
import com.example.marginalia.ui.home.HomeScreen
import com.example.marginalia.ui.home.HomeTab
import com.example.marginalia.ui.theme.Cream
import com.example.marginalia.ui.theme.MarginaliaTheme
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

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

private fun Context.comingSoon(feature: String) = toast("$feature belum tersedia")


private fun NavHostController.navigateClearingStack(route: String) {
    navigate(route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

@Composable
private fun MarginaliaApp() {

    var startDestination by remember { mutableStateOf<String?>(null) }
    LaunchedEffect(Unit) {
        val status = AuthRepository.sessionStatus.first { it !is SessionStatus.Initializing }
        startDestination =
            if (status is SessionStatus.Authenticated) NavDestination.Beranda else NavDestination.Masuk
    }

    val start = startDestination
    if (start == null) {
        Box(Modifier.fillMaxSize().background(Cream))
        return
    }

    val navController = rememberNavController()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    NavHost(navController = navController, startDestination = start) {
        composable(NavDestination.Masuk) {
            LoginScreen(
                onLoginSuccess = { navController.navigateClearingStack(NavDestination.Beranda) },
                onForgotPassword = { context.comingSoon("Lupa kata sandi") },
                onGoogleLogin = { context.comingSoon("Masuk dengan Google") },
                onGoToRegister = { navController.navigate(NavDestination.Daftar) { launchSingleTop = true } }
            )
        }
        composable(NavDestination.Daftar) {
            RegisterScreen(
                onRegistered = { result ->
                    when (result) {
                        SignUpResult.SignedIn ->
                            navController.navigateClearingStack(NavDestination.Beranda)

                        SignUpResult.NeedsEmailConfirmation -> {
                            context.toast("Akun dibuat. Cek email Anda untuk verifikasi, lalu masuk.", long = true)
                            if (!navController.popBackStack(NavDestination.Masuk, inclusive = false)) {
                                navController.navigateClearingStack(NavDestination.Masuk)
                            }
                        }
                    }
                },
                onGoogleRegister = { context.comingSoon("Daftar dengan Google") },
                onGoToLogin = {
                    if (!navController.popBackStack(NavDestination.Masuk, inclusive = false)) {
                        navController.navigateClearingStack(NavDestination.Masuk)
                    }
                }
            )
        }
        composable(NavDestination.Beranda) {
            HomeScreen(
                onLogoutClick = {
                    scope.launch {
                        runCatching { AuthRepository.signOut() }
                        navController.navigateClearingStack(NavDestination.Masuk)
                    }
                },
                onTabClick = { tab ->
                    if (tab != HomeTab.Beranda) context.comingSoon("Halaman ${tab.label}")
                }
            )
        }
    }
}
