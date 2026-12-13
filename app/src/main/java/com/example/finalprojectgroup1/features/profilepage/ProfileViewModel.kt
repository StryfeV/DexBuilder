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

// ViewModel for the profile page. loads and manages trainer details, statistics, description, and edit state
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val teamRepository = TeamRepository(TeamsDbHelper(application))

    // trainer profile username
    var username by mutableStateOf("Pokemon Trainer 123")
        private set

    // trainer rank / title
    var trainerTitle by mutableStateOf("Dex Collector")
        private set

    // trainer description / bio
    var bio by mutableStateOf("Users bio... Something something something")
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

    // --- Profile Editing State ---
    var showEditDialog by mutableStateOf(false)
        private set

    var editUsernameInput by mutableStateOf("")
        private set

    var editTitleInput by mutableStateOf("")
        private set

    var editBioInput by mutableStateOf("")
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

    // refresh saved team count from local repository
    fun refreshStats() {
        totalTeams = teamRepository.getAllTeams().size
    }

    // update search query text as user types
    fun onSearchQueryChanged(newValue: String) {
        searchQuery = newValue
    }

    // Edit Dialog Actions
    fun openEditDialog() {
        editUsernameInput = username
        editTitleInput = trainerTitle
        editBioInput = bio
        showEditDialog = true
    }

    fun dismissEditDialog() {
        showEditDialog = false
    }

    fun onEditUsernameChanged(newValue: String) {
        editUsernameInput = newValue
    }

    fun onEditTitleChanged(newValue: String) {
        editTitleInput = newValue
    }

    fun onEditBioChanged(newValue: String) {
        editBioInput = newValue
    }

    fun saveProfile() {
        if (editUsernameInput.isNotBlank()) {
            username = editUsernameInput.trim()
        }
        if (editTitleInput.isNotBlank()) {
            trainerTitle = editTitleInput.trim()
        }
        bio = editBioInput.trim()
        showEditDialog = false
    }

    // load trainer profile information, team stats, and pokemon list
    fun loadProfileData() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                // refresh team count from local repository
                refreshStats()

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
