package com.duoc.loginapp.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duoc.loginapp.ui.screen.CrearContrasenaScreen
import com.duoc.loginapp.ui.screen.LoginScreen
import com.duoc.loginapp.ui.screen.MainGuardianScreen
import com.duoc.loginapp.ui.screen.RegistroScreen
import com.duoc.loginapp.viewmodel.UsuarioViewModel

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val usuarioViewModel: UsuarioViewModel = viewModel()

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                viewModel = usuarioViewModel,
                onLoginSuccess = {
                    navController.navigate("main") {
                        popUpTo("login") { inclusive = true }
                    }
                },
                onNavigateToRegistro = { navController.navigate("registro") }
            )
        }

        composable("registro") {
            RegistroScreen(
                navController = navController,
                viewModel = usuarioViewModel
            )
        }

        composable("main") {
            MainGuardianScreen(
                viewModel = usuarioViewModel,
                onLogout = {
                    navController.navigate("login") {
                        popUpTo("main") { inclusive = true }
                    }
                }
            )
        }

        composable("crear_contrasena") {
            CrearContrasenaScreen(
                navController = navController,
                viewModel = usuarioViewModel
            )
        }
    }
}