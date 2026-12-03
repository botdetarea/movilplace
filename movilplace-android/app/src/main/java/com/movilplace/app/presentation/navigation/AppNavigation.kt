package com.movilplace.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.movilplace.app.presentation.auth.LoginScreen
import com.movilplace.app.presentation.auth.RegisterScreen
import com.movilplace.app.presentation.auth.WelcomeScreen
import com.movilplace.app.presentation.comparison.ComparisonScreen
import com.movilplace.app.presentation.home.HomeScreen
import com.movilplace.app.presentation.seller.ManagePublicationsScreen
import com.movilplace.app.presentation.seller.RegisterStoreScreen
import com.movilplace.app.presentation.seller.SellerDashboardScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "welcome") {
        composable("welcome") { WelcomeScreen(navController) }
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("home/{userName}/{role}/{userId}") { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Usuario"
            val role = backStackEntry.arguments?.getString("role") ?: "comprador"
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 1
            HomeScreen(userName, role, userId, navController)
        }
        composable("compare/{productId}/{productName}") { backStackEntry ->
            val productId = backStackEntry.arguments?.getString("productId")?.toIntOrNull() ?: 0
            val productName = backStackEntry.arguments?.getString("productName") ?: "Producto"
            ComparisonScreen(productId, productName, 1, navController)
        }
        composable("seller_dashboard/{userName}/{userId}") { backStackEntry ->
            val userName = backStackEntry.arguments?.getString("userName") ?: "Vendedor"
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 1
            SellerDashboardScreen(userName, userId, navController)
        }
        composable("register_store/{userId}") { backStackEntry ->
            val userId = backStackEntry.arguments?.getString("userId")?.toIntOrNull() ?: 1
            RegisterStoreScreen(userId, navController)
        }
        composable("manage_publications/{storeId}/{storeName}") { backStackEntry ->
            val storeId = backStackEntry.arguments?.getString("storeId")?.toIntOrNull() ?: 0
            val storeName = backStackEntry.arguments?.getString("storeName") ?: "Tienda"
            ManagePublicationsScreen(storeId, storeName, navController)
        }
    }
}
