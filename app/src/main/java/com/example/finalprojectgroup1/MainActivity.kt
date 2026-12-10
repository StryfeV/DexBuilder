package com.example.finalprojectgroup1

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import com.example.finalprojectgroup1.features.editteam.EditTeamScreen
import com.example.finalprojectgroup1.features.teamspage.TeamScreen

import com.example.finalprojectgroup1.features.pokemondetails.PokemonDetailsScreen


// had to switch to this from the old XML views one, putting in my screens for testing

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // TODO: (nav) replace TeamScreen() with the NavHost
            // i had to remove the old empty views activity screen so this is here for now, when you do nav just remove these
            //  TeamScreen() is a temporary placeholder so the app runs
            //PokemonDetailsScreen(name = "venusaur", onBackClick = {})
            // TeamScreen()
            EditTeamScreen(teamId = 1, onBackClick = {}, onSaved = {})
        }
    }
}