package com.example.marginalia

import android.content.Context
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.marginalia.ui.book.AddBookScreen
import com.example.marginalia.ui.book.BookDetailScreen
import com.example.marginalia.ui.book.BookListScreen
import com.example.marginalia.ui.book.BookSearchScreen
import com.example.marginalia.ui.book.BookViewModel
import com.example.marginalia.ui.book.EditBookScreen
import com.example.marginalia.ui.book.ReadingListScreen
import com.example.marginalia.ui.navigation.NavTabEnum
import com.example.marginalia.ui.profile.EditProfileScreen
import com.example.marginalia.ui.profile.FavoriteBookPickerScreen
import com.example.marginalia.ui.profile.NoAccountScreen
import com.example.marginalia.ui.profile.ProfileScreen
import com.example.marginalia.ui.profile.ProfileViewModel
import com.example.marginalia.ui.theme.MarginaliaTheme
import com.example.marginalia.ui.thread.CreateThreadScreen
import com.example.marginalia.ui.thread.EditThreadScreen
import com.example.marginalia.ui.thread.ThreadDetailScreen
import com.example.marginalia.ui.thread.ThreadListScreen
import com.example.marginalia.ui.thread.ThreadSearchScreen
import com.example.marginalia.ui.thread.ThreadViewModel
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
    bookViewModel: BookViewModel = viewModel(),
    threadViewModel: ThreadViewModel = viewModel()
) {
    val navController = rememberNavController()
    val context = LocalContext.current

    val sessionStatus by authViewModel.sessionStatus.collectAsStateWithLifecycle(
        initialValue = SessionStatus.Initializing
    )
    val isLoggedIn = sessionStatus is SessionStatus.Authenticated

    // Muat ulang data thread spesifik pengguna saat status login berubah
    LaunchedEffect(isLoggedIn) {
        if (sessionStatus !is SessionStatus.Initializing) {
            threadViewModel.loadInitialData()
        }
    }

    // Tutup layar auth dan kembali ke layar sebelumnya (Profil / Detail Thread / Beranda)
    val finishAuthFlow: () -> Unit = {
        val poppedMasuk = navController.popBackStack(NavDestination.Masuk, inclusive = true)
        val poppedDaftar = if (!poppedMasuk) {
            navController.popBackStack(NavDestination.Daftar, inclusive = true)
        } else false

        if (!poppedMasuk && !poppedDaftar) {
            navController.navigateClearingStack(NavDestination.Beranda)
        }
    }

    val handleBottomTabClick: (NavTabEnum) -> Unit = { tab ->
        when (tab) {
            NavTabEnum.Beranda -> navController.navigateClearingStack(NavDestination.Beranda)
            NavTabEnum.DaftarBaca -> navController.navigate(NavDestination.DaftarBaca) { launchSingleTop = true }
            NavTabEnum.Thread -> navController.navigate(NavDestination.Thread) { launchSingleTop = true }
            NavTabEnum.Profil -> navController.navigate(NavDestination.Profil) { launchSingleTop = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = NavDestination.Beranda
    ) {
        // 1. HALAMAN UTAMA (DAFTAR BUKU + NAVIGASI)
        composable(NavDestination.Beranda) {
            BookListScreen(
                viewModel = bookViewModel,
                authViewModel = authViewModel,
                selectedTab = NavTabEnum.Beranda,
                onTabClick = handleBottomTabClick,
                onSearchClick = {
                    navController.navigate(NavDestination.CariBuku) { launchSingleTop = true }
                },
                onBookClick = { book ->
                    navController.navigate(NavDestination.detailBukuRoute(book.id)) { launchSingleTop = true }
                },
                onAddBookClick = {
                    navController.navigate(NavDestination.TambahBuku) { launchSingleTop = true }
                },
                onSeeMoreReadingListClick = {
                    navController.navigate(NavDestination.DaftarBaca) { launchSingleTop = true }
                }
            )
        }

        composable(NavDestination.CariBuku) {
            BookSearchScreen(
                viewModel = bookViewModel,
                onBackClick = { navController.popBackStack() },
                onBookClick = { book ->
                    navController.navigate(NavDestination.detailBukuRoute(book.id)) { launchSingleTop = true }
                }
            )
        }

        // 2. HALAMAN MASUK (LOGIN)
        composable(NavDestination.Masuk) {
            LoginScreen(
                viewModel = authViewModel,
                onLoginSuccess = finishAuthFlow,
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
                    finishAuthFlow()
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

        // 4. HALAMAN LUPA KATA SANDI (OTP CODES RESET PASSWORD)
        composable(NavDestination.LupaKataSandi) {
            ForgotPasswordScreen(
                viewModel = authViewModel,
                onResetSuccess = {
                    context.toast("Kata sandi berhasil diperbarui!", long = true)
                    finishAuthFlow()
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // 5. HALAMAN PROFIL
        composable(NavDestination.Profil) {
            if (isLoggedIn) {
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
                        // Jika parameter onThreadClick di ProfileScreen mengirim threadId: String,
                        // ganti menjadi: navController.navigate(NavDestination.detailThreadRoute(it))
                        navController.navigate(NavDestination.Thread) { launchSingleTop = true }
                    },
                    onLogoutClick = {
                        authViewModel.logout()
                        context.toast("Berhasil keluar dari akun")
                    }
                )
            } else {
                NoAccountScreen(
                    selectedTab = NavTabEnum.Profil,
                    onTabClick = handleBottomTabClick,
                    onNavigateToRegister = {
                        authViewModel.clearError()
                        navController.navigate(NavDestination.Daftar) { launchSingleTop = true }
                    },
                    onNavigateToLogin = {
                        authViewModel.clearError()
                        navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                    }
                )
            }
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
                    navController.navigate(NavDestination.Thread) { launchSingleTop = true }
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

        // 9. DAFTAR BACA & DETAIL BUKU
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
                    navController.navigate(NavDestination.Thread) { launchSingleTop = true }
                },
                onEditBookClick = { book ->
                    navController.navigate(NavDestination.editBukuRoute(book.id)) { launchSingleTop = true }
                },
                onRequireLogin = {
                    context.toast("Silakan masuk terlebih dahulu untuk menambahkan buku ke rak baca")
                    navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                }
            )
        }

        // 9b. TAMBAH & EDIT BUKU
        composable(NavDestination.TambahBuku) {
            AddBookScreen(
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onSaved = {
                    context.toast("Buku berhasil ditambahkan")
                    bookViewModel.loadBooks()
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = NavDestination.EditBuku,
            arguments = listOf(navArgument("bookId") { type = NavType.StringType })
        ) { backStackEntry ->
            val bookId = backStackEntry.arguments?.getString("bookId")
            val bookUiState by bookViewModel.uiState.collectAsStateWithLifecycle()
            val detailUiState by bookViewModel.detailUiState.collectAsStateWithLifecycle()

            val book = bookUiState.catalogBooks.firstOrNull { it.id == bookId }
                ?: detailUiState.book?.takeIf { it.id == bookId }

            LaunchedEffect(bookId) {
                if (book == null && bookId != null) {
                    bookViewModel.selectBook(bookId)
                }
            }

            EditBookScreen(
                book = book,
                authViewModel = authViewModel,
                onBackClick = { navController.popBackStack() },
                onSaved = {
                    context.toast("Perubahan buku disimpan")
                    bookViewModel.loadBooks()
                    bookId?.let { bookViewModel.selectBook(it) }
                    navController.popBackStack()
                }
            )
        }

        // 10. HALAMAN UTAMA THREAD
        composable(NavDestination.Thread) {
            ThreadListScreen(
                viewModel = threadViewModel,
                selectedTab = NavTabEnum.Thread,
                onTabClick = handleBottomTabClick,
                onBackClick = { navController.popBackStack() },
                onSearchBarClick = {
                    navController.navigate(NavDestination.CariThread) { launchSingleTop = true }
                },
                onCreateThreadClick = {
                    if (isLoggedIn) {
                        navController.navigate(NavDestination.BuatThread) { launchSingleTop = true }
                    } else {
                        context.toast("Silakan masuk terlebih dahulu untuk membuat thread")
                        navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                    }
                },
                onEditThreadClick = { threadId ->
                    navController.navigate(NavDestination.editThreadRoute(threadId)) { launchSingleTop = true }
                },
                onThreadClick = { threadId ->
                    navController.navigate(NavDestination.detailThreadRoute(threadId)) { launchSingleTop = true }
                }
            )
        }

        // 11. PENCARIAN THREAD
        composable(NavDestination.CariThread) {
            ThreadSearchScreen(
                viewModel = threadViewModel,
                onBackClick = { navController.popBackStack() },
                onThreadClick = { threadId ->
                    navController.navigate(NavDestination.detailThreadRoute(threadId)) { launchSingleTop = true }
                },
                onEditThreadClick = { threadId ->
                    navController.navigate(NavDestination.editThreadRoute(threadId)) { launchSingleTop = true }
                }
            )
        }

        // 12. BUAT THREAD BARU
        composable(NavDestination.BuatThread) {
            CreateThreadScreen(
                viewModel = threadViewModel,
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    context.toast("Thread berhasil dibuat")
                    navController.popBackStack()
                }
            )
        }

        // 13. EDIT THREAD
        composable(
            route = NavDestination.EditThread,
            arguments = listOf(navArgument("threadId") { type = NavType.StringType })
        ) { backStackEntry ->
            val threadId = backStackEntry.arguments?.getString("threadId")
            EditThreadScreen(
                threadId = threadId,
                viewModel = threadViewModel,
                onBackClick = { navController.popBackStack() },
                onSuccess = {
                    context.toast("Perubahan thread disimpan")
                    navController.popBackStack()
                }
            )
        }

        // 14. HALAMAN DETAIL THREAD & DISKUSI
        composable(
            route = NavDestination.DetailThread,
            arguments = listOf(navArgument("threadId") { type = NavType.StringType })
        ) { backStackEntry ->
            val threadId = backStackEntry.arguments?.getString("threadId")
            ThreadDetailScreen(
                threadId = threadId,
                viewModel = threadViewModel,
                selectedTab = NavTabEnum.Thread,
                onTabClick = handleBottomTabClick,
                onCloseClick = { navController.popBackStack() },
                onEditClick = { id ->
                    navController.navigate(NavDestination.editThreadRoute(id)) { launchSingleTop = true }
                },
                onDeleteSuccess = {
                    context.toast("Thread berhasil dihapus")
                    navController.popBackStack()
                },
                onRequireLogin = {
                    context.toast("Silakan masuk terlebih dahulu")
                    navController.navigate(NavDestination.Masuk) { launchSingleTop = true }
                }
            )
        }
    }
}