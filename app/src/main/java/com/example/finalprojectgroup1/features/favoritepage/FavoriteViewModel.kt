package com.example.finalprojectgroup1.features.favoritepage

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectgroup1.R
import com.example.finalprojectgroup1.data.model.PokedexEntry
import com.example.finalprojectgroup1.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

// ViewModel for the favorite page -- loads and manages the user's favorite pokemon
class FavoriteViewModel : ViewModel() {

    // list of favorite pokemon entries returned by the api
    var pokemonList by mutableStateOf<List<PokedexEntry>>(emptyList())
        private set

    // set of favorite pokemon names for quick lookups
    private var favoriteNames by mutableStateOf<Set<String>>(emptySet())

    // search query -- value defaults to empty string
    var searchQuery by mutableStateOf("")
        private set

    // true while api call or data loading is running
    var isLoading by mutableStateOf(false)
        private set

    // holds error message string resource ID if loading fails
    var errorMessage by mutableStateOf<Int?>(null)
        private set

    // filter list --- returns favorite pokemon matching current search query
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

    // favorite list loads when viewmodel is created
    init {
        loadPokemon()
    }

    // update search query text as user types
    fun onSearchQueryChanged(newValue: String) {
        searchQuery = newValue
    }

    // check if a pokemon is marked as a favorite
    fun isFavorite(pokemonName: String): Boolean {
        return favoriteNames.contains(pokemonName.lowercase())
    }

    // add or remove a pokemon entry from the user's favorites
    fun toggleFavorite(entry: PokedexEntry) {
        val nameLower = entry.name.lowercase()
        if (favoriteNames.contains(nameLower)) {
            favoriteNames = favoriteNames - nameLower
            pokemonList = pokemonList.filter { it.name.lowercase() != nameLower }
        } else {
            favoriteNames = favoriteNames + nameLower
            pokemonList = pokemonList + entry
        }
    }

    // calling api to fetch initial list of favorite pokemon
    fun loadPokemon() {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                val response = RetrofitInstance.api.getPokemonList()
                val entries = mutableListOf<PokedexEntry>()
                var number = 1
                for (pokemon in response.results) {
                    entries += PokedexEntry(number, pokemon.name)
                    number++
                }
                pokemonList = entries
                favoriteNames = entries.map { it.name.lowercase() }.toSet()
            } catch (e: Exception) {
                // no internet or api failed
                errorMessage = R.string.pokedex_error
            } finally {
                isLoading = false
            }
        }
    }
}
