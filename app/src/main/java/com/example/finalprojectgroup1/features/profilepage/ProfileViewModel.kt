package com.example.finalprojectgroup1.features.profilepage

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectgroup1.R
import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.PokedexEntry
import com.example.finalprojectgroup1.data.remote.RetrofitInstance
import com.example.finalprojectgroup1.data.repository.TeamRepository
import kotlinx.coroutines.launch

// ViewModel for the profile page. loads and manages trainer details, statistics, and favorite pokemon
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val teamRepository = TeamRepository(TeamsDbHelper(application))

    // trainer profile username
    var username by mutableStateOf("Pokémon Trainer")
        private set

    // trainer rank / title
    var trainerTitle by mutableStateOf("Dex Collector")
        private set

    // total number of saved teams
    var totalTeams by mutableIntStateOf(0)
        private set

    // list of pokemon entries returned by the api
    var pokemonList by mutableStateOf<List<PokedexEntry>>(emptyList())
        private set

    // search query -- value defaults to empty string
    var searchQuery by mutableStateOf("")
        private set

    // true while api call or data loading is running
    var isLoading by mutableStateOf(false)
        private set

    // holds error message string resource ID if loading fails
    var errorMessage by mutableStateOf<Int?>(null)
        private set

    // filter list --- returns pokemon matching current search query
    val filteredPokemon: List<PokedexEntry>
        get() {
            if (searchQuery.isBlank()) {
                return pokemonList
            }
            val results = mutableListOf<PokedexEntry>()
            for (pokemon in pokemonList) {
                if (pokemon.name.contains(searchQuery, ignoreCase = true)) {
                    results += pokemon
                }
            }
            return results
        }

    // profile data loads when viewmodel is created
    init {
        loadProfileData()
    }

    // update search query text as user types
    fun onSearchQueryChanged(newValue: String) {
        searchQuery = newValue
    }

    // update trainer username
    fun updateUsername(newName: String) {
        if (newName.isNotBlank()) {
            username = newName
        }
    }

    // load trainer profile information, team stats, and pokemon list
    fun loadProfileData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // fetch team count from local repository
                totalTeams = teamRepository.getAllTeams().size

                // fetch pokemon entries from pokeapi
                val response = RetrofitInstance.api.getPokemonList()
                val entries = mutableListOf<PokedexEntry>()
                var number = 1
                for (pokemon in response.results) {
                    entries += PokedexEntry(number, pokemon.name)
                    number++
                }
                pokemonList = entries
            } catch (e: Exception) {
                // no internet or api failed
                errorMessage = R.string.pokedex_error
            } finally {
                isLoading = false
            }
        }
    }
}
