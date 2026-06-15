package com.example.auth

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.auth.ui.theme.HomeScreen
import com.example.auth.ui.theme.LoginScreen
import com.example.auth.ui.theme.RegisterScreen
import com.example.auth.viewmodel.AuthViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            // Creamos el controlador de navegación y el ViewModel
            val navController = rememberNavController()
            val authViewModel: AuthViewModel = viewModel()

            // Definimos las rutas de la app
            NavHost(navController = navController, startDestination = "login") {

                // Ruta del Login
                composable("login") {
                    LoginScreen(
                        viewModel = authViewModel,
                        onNavigateToHome = {
                            navController.navigate("home") {
                                popUpTo("login") { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate("register") // Navega a la nueva pantalla
                        }
                    )
                }

                // NUEVA: Ruta de Registro
                composable("register") {
                    RegisterScreen(
                        viewModel = authViewModel,
                        onNavigateBack = {
                            navController.popBackStack() // Regresa al Login
                        }
                    )
                }

                // Ruta del Inicio (Home)
                composable("home") {
                    HomeScreen(
                        viewModel = authViewModel,
                        onLogout = {
                            navController.navigate("login") {
                                popUpTo("home") { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}