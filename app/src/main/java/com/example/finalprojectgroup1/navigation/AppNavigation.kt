package com.example.finalprojectgroup1.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.finalprojectgroup1.features.pokedex.PokedexScreen
import com.example.finalprojectgroup1.features.pokemondetails.PokemonDetailsScreen
import com.example.finalprojectgroup1.features.splashscreen.SplashScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "splash"
    ) {
        composable("splash") {
            LaunchedEffect(Unit) {
                delay(1_500L)
                navController.navigate("pokedex") {
                    popUpTo("splash") { inclusive = true }
                    launchSingleTop = true
                }
            }

            SplashScreen()
        }

        composable("pokedex") {
            PokedexScreen(
                onPokemonClick = { name ->
                    navController.navigate("details/${Uri.encode(name)}")
                }
            )
        }

        composable(
            route = "details/{name}",
            arguments = listOf(navArgument("name") { type = NavType.StringType })
        ) { entry ->
            val name = requireNotNull(entry.arguments?.getString("name"))

            PokemonDetailsScreen(
                name = name,
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}