package com.example.finalprojectgroup1.features.pokemondetails

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.finalprojectgroup1.R
import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.PokemonDetail
import com.example.finalprojectgroup1.data.model.Team
import com.example.finalprojectgroup1.data.model.TeamMember
import com.example.finalprojectgroup1.data.remote.RetrofitInstance
import com.example.finalprojectgroup1.data.repository.TeamRepository
import com.example.finalprojectgroup1.features.editteam.AddMemberValidation
import com.example.finalprojectgroup1.features.editteam.validateAddMember
import kotlinx.coroutines.launch

// ViewModel for the details page -- loads one pokemon by name
class PokemonDetailViewModel(application: Application) : AndroidViewModel(application) {

    private val teamRepository = TeamRepository(TeamsDbHelper(application))
    // the loaded pokemon -- null until the api call finishes
    var pokemon by mutableStateOf<PokemonDetail?>(null)
        private set

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<Int?>(null)
        private set

    // --- "add to team" dialog ---
    var showAddDialog by mutableStateOf(false)
        private set
    var teams by mutableStateOf<List<Team>>(emptyList())
        private set
    var selectedTeamId by mutableStateOf<Long?>(null)
        private set
    var levelInput by mutableStateOf("50")
        private set
    var addError by mutableStateOf<AddMemberValidation?>(null)
        private set

    fun openAddDialog() {
        teams = teamRepository.getAllTeams()
        selectedTeamId = teams.firstOrNull()?.id   // first team picked by default
        levelInput = "50"
        addError = null
        showAddDialog = true
    }
    fun dismissAddDialog() { showAddDialog = false }

    fun selectTeam(id: Long) {
        selectedTeamId = id
        addError = null
    }

    fun onLevelChanged(newValue: String) {
        levelInput = newValue
        addError = null
    }

    // same rules as Edit Team -- shared validateAddMember
    fun confirmAdd(pokemonName: String) {
        val team = teams.find { it.id == selectedTeamId } ?: return
        val result = validateAddMember(team, pokemonName, levelInput.toIntOrNull())

        if (result == AddMemberValidation.Valid) {
            teamRepository.updateTeam(
                team.copy(members = team.members + TeamMember(
                    pokemonName.lowercase(),
                    levelInput.toInt()
                )
                )
            )   // also syncs to firestore
            showAddDialog = false
        } else {
            addError = result
        }
    }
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