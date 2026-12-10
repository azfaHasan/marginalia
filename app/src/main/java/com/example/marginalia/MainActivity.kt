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
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.marginalia.ui.auth.AuthViewModel
import com.example.marginalia.ui.auth.ForgotPasswordScreen
import com.example.marginalia.ui.auth.LoginScreen
import com.example.marginalia.ui.auth.RegisterScreen
import com.example.marginalia.ui.book.BookDetailScreen
import com.example.marginalia.ui.book.BookViewModel
import com.example.marginalia.ui.book.ReadingListScreen
import com.example.marginalia.ui.home.HomeScreen
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.profile.EditProfileScreen
import com.example.marginalia.ui.profile.EmbeddedProfileContent
import com.example.marginalia.ui.profile.FavoriteBookPickerScreen
import com.example.marginalia.ui.profile.ProfileScreen
import com.example.marginalia.ui.profile.ProfileViewModel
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
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    bookViewModel: BookViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val sessionStatus by authViewModel.sessionStatus.collectAsStateWithLifecycle(
        initialValue = SessionStatus.Initializing
    )
    val isLoggedIn = sessionStatus is SessionStatus.Authenticated

    val handleBottomTabClick: (NavTabEnum) -> Unit = { tab ->
        when (tab) {
            NavTabEnum.Beranda -> navController.navigateClearingStack(NavDestination.Beranda)
            NavTabEnum.DaftarBaca -> navController.navigate(NavDestination.DaftarBaca) { launchSingleTop = true }
            NavTabEnum.Thread -> context.toast("Halaman Thread belum tersedia")
            NavTabEnum.Profil -> navController.navigate(NavDestination.Profil) { launchSingleTop = true }
        }
    }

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
                },
                authenticatedAccountContent = {
                    EmbeddedProfileContent(
                        viewModel = profileViewModel,
                        onEditProfileClick = {
                            navController.navigate(NavDestination.EditProfil) { launchSingleTop = true }
                        },
                        onBookClick = { bookId ->
                            navController.navigate(NavDestination.detailBukuRoute(bookId)) { launchSingleTop = true }
                        },
                        onThreadClick = {
                            context.toast("Detail thread akan tersedia setelah modul Forum digabungkan")
                        },
                        onLogoutClick = {
                            authViewModel.logout()
                            context.toast("Berhasil keluar dari akun")
                        }
                    )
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

        // 5. SHOWCASE PROFILE (OWN PROFILE)
        composable(NavDestination.Profil) {
            ProfileScreen(
                targetUserId = null,
                viewModel = profileViewModel,
                selectedTab = NavTabEnum.Profil,
                onTabClick = handleBottomTabClick,
                onEditProfileClick = {
                    navController.navigate(NavDestination.EditProfil) { launchSingleTop = true }
                },
                onBookClick = { bookId ->
                    navController.navigate(NavDestination.detailBukuRoute(bookId)) { launchSingleTop = true }
                },
                onThreadClick = {
                    context.toast("Detail thread akan tersedia setelah modul Forum digabungkan")
                },
                onLogoutClick = {
                    authViewModel.logout()
                    context.toast("Berhasil keluar dari akun")
                    navController.navigateClearingStack(NavDestination.Beranda)
                }
            )
        }

        // 6. SHOWCASE PROFILE (PUBLIC PROFILE)
        composable(
            route = NavDestination.ProfilPublik,
            arguments = listOf(navArgument("userId") { type = NavType.StringType })
        ) { backStackEntry ->
            val targetUserId = backStackEntry.arguments?.getString("userId")
            val publicProfileViewModel: ProfileViewModel = viewModel()
            ProfileScreen(
                targetUserId = targetUserId,
                viewModel = publicProfileViewModel,
                onBackClick = { navController.popBackStack() },
                onBookClick = { bookId ->
                    navController.navigate(NavDestination.detailBukuRoute(bookId)) { launchSingleTop = true }
                },
                onThreadClick = {
                    context.toast("Detail thread akan tersedia setelah modul Forum digabungkan")
                }
            )
        }

        // 7. EDIT PROFILE
        composable(NavDestination.EditProfil) {
            EditProfileScreen(
                viewModel = profileViewModel,
                onBackClick = { navController.popBackStack() },
                onPickFavoriteBooksClick = {
                    navController.navigate(NavDestination.PilihBukuFavorit) { launchSingleTop = true }
                },
                onSaveSuccess = {
                    context.toast("Profil berhasil diperbarui")
                    navController.popBackStack()
                }
            )
        }

        // 8. PILIH BUKU FAVORIT
        composable(NavDestination.PilihBukuFavorit) {
            FavoriteBookPickerScreen(
                viewModel = profileViewModel,
                onBackClick = { navController.popBackStack() },
                onApplyClick = { navController.popBackStack() }
            )
        }

        // 9. DAFTAR BACA & DETAIL BUKU (INTEGRASI SPS SECTION 5)
        composable(NavDestination.DaftarBaca) {
            ReadingListScreen(
                viewModel = bookViewModel,
                selectedTab = NavTabEnum.DaftarBaca,
                onTabClick = handleBottomTabClick,
                onBookClick = { book ->
                    navController.navigate(NavDestination.detailBukuRoute(book.id)) { launchSingleTop = true }
                }
            )
        }

        composable(
            route = NavDestination.DetailBuku,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            BookDetailScreen(
                bookId = bookId,
                viewModel = bookViewModel,
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onThreadClick = {
                    context.toast("Forum diskusi buku akan tersedia setelah modul Forum digabungkan")
                }
            )
        }
    }
}
