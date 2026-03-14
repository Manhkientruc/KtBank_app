package com.example.ktbank_app.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.*
import com.example.ktbank_app.screens.*

@Composable
fun AppNavigation() {

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "login") {

        composable("login") {
            LoginScreen(navController)
        }

        composable("register") {
            RegisterScreen(navController)
        }

        composable("home") {
            HomeScreen(navController)
        }

        composable("transfer/{qr}") { backStackEntry ->

            val qr = backStackEntry.arguments?.getString("qr")

            TransferScreen(
                navController = navController,
                qrData = qr
            )
        }

        composable("qr") {
            QRScreen(navController)
        }

        composable("history") {
            HistoryScreen()
        }

        composable("scanqr") {
            ScanQRScreen(navController)
        }
    }
}