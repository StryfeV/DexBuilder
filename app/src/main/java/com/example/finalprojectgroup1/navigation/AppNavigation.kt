package com.example.finalprojectgroup1.navigation

import android.net.Uri
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finalprojectgroup1.features.editteam.EditTeamScreen
import com.example.finalprojectgroup1.features.favoritepage.FavoriteScreen
import com.example.finalprojectgroup1.features.favoritepage.FavoriteViewModel
import com.example.finalprojectgroup1.features.profilepage.ProfileScreen
import com.example.finalprojectgroup1.features.pokedex.PokedexScreen
import com.example.finalprojectgroup1.features.pokemondetails.PokemonDetailsScreen
import com.example.finalprojectgroup1.features.splashscreen.SplashScreen
import com.example.finalprojectgroup1.features.teamspage.TeamScreen
import kotlinx.coroutines.delay

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val favoriteViewModel: FavoriteViewModel = viewModel()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    // Bottom navigation is only shown on the main app screens.
    val topLevelRoutes = setOf("pokedex", "favorites", "teams", "profile")
    val showBottomNavigation = currentRoute in topLevelRoutes

    // Keeps the top-level destinations on the back stack and restores their saved state.
    fun navigateTopLevel(route: String) {
        if (currentRoute == route) return
        navController.navigate(route) {
            popUpTo("pokedex") {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    // Encodes the name of pokemon
    fun openPokemonDetails(name: String) {
        navController.navigate("details/${Uri.encode(name)}")
    }

    Scaffold(
        bottomBar = {
            if (showBottomNavigation) {
                NavigationBar {
                    NavigationBarItem(
                        selected = currentRoute == "pokedex",
                        onClick = { navigateTopLevel("pokedex") },
                        icon = { Icon(Icons.Default.Home, contentDescription = "Pokedex") },
                        label = { Text("Pokedex") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "favorites",
                        onClick = { navigateTopLevel("favorites") },
                        icon = { Icon(Icons.Default.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "teams",
                        onClick = { navigateTopLevel("teams") },
                        icon = { Icon(Icons.Default.Groups, contentDescription = "Teams") },
                        label = { Text("Teams") }
                    )
                    NavigationBarItem(
                        selected = currentRoute == "profile",
                        onClick = { navigateTopLevel("profile") },
                        icon = { Icon(Icons.Default.AccountCircle, contentDescription = "Profile") },
                        label = { Text("Profile") }
                    )
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "splash",
            modifier = Modifier.padding(paddingValues)
        ) {
            // Show the splash screen briefly before opening to the Pokedex.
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
                PokedexScreen(onPokemonClick = ::openPokemonDetails)
            }

            composable("favorites") {
                FavoriteScreen(
                    onPokemonClick = ::openPokemonDetails,
                    viewModel = favoriteViewModel
                )
            }

            composable("teams") {
                TeamScreen(
                    onEditTeam = { teamId ->
                        navController.navigate("editTeam/$teamId")
                    }
                )
            }

            composable("profile") {
                ProfileScreen(
                    onPokemonClick = ::openPokemonDetails,
                    onFavoritesClick = { navigateTopLevel("favorites") }
                )
            }

            // Reads the Pokemon's name from the route before displaying its details.
            composable(
                route = "details/{name}",
                arguments = listOf(navArgument("name") { type = NavType.StringType })
            ) { entry ->
                val name = requireNotNull(entry.arguments?.getString("name"))

                PokemonDetailsScreen(
                    name = name,
                    onBackClick = { navController.popBackStack() },
                    isFavourite = favoriteViewModel.isFavorite(name),
                    onFavouriteClick = { favoriteViewModel.toggleFavorite(name) }
                )
            }

            //
            composable(
                route = "editTeam/{teamId}",
                arguments = listOf(navArgument("teamId") { type = NavType.LongType })
            ) { entry ->
                val teamId = requireNotNull(entry.arguments?.getLong("teamId"))

                // Self explanatory
                EditTeamScreen(
                    teamId = teamId,
                    onBackClick = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}
