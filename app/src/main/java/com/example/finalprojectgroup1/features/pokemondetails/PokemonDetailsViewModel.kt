package com.example.finalprojectgroup1.features.pokemondetails

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectgroup1.R
import com.example.finalprojectgroup1.data.model.PokemonDetail
import com.example.finalprojectgroup1.data.remote.RetrofitInstance
import kotlinx.coroutines.launch

// ViewModel for the details page -- loads one pokemon by name
class PokemonDetailViewModel : ViewModel() {

    // the loaded pokemon -- null until the api call finishes
    var pokemon by mutableStateOf<PokemonDetail?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<Int?>(null)
        private set

    // called from the screen with the name from navigation
    fun loadPokemon(name: String) {
        viewModelScope.launch {
            isLoading = true
            errorMessage = null
            try {
                 pokemon = RetrofitInstance.api.getPokemon(name)
            } catch (e: Exception) {
                errorMessage = R.string.pokemon_details_error
            } finally { isLoading = false }
        }
    }
}