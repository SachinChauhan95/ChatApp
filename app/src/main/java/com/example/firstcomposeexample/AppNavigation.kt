package com.example.firstcomposeexample

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "home"
    ) {

        composable("home") {
            HomeScreen(navController)
        }

        composable("details/{name}/{count}") { backStackEntry ->
            val name = backStackEntry.arguments?.getString("name")
            val count = backStackEntry.arguments?.getString("count")?.toIntOrNull()

            DetailScreen(
                name = name ?: "Guest",
                count = count ?: 0,
                navController = navController
            )
        }
    }
}