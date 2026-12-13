package com.example.finalprojectgroup1.features.teamspage

import androidx.lifecycle.AndroidViewModel
import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.Team
import com.example.finalprojectgroup1.data.repository.TeamRepository

// ViewModel for teams page -- loads, creates, renames, deletes teams
class TeamsViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = TeamRepository(TeamsDbHelper(application))

    var teams by mutableStateOf<List<Team>>(emptyList())
        private set

    var showTeamDialog by mutableStateOf(false)
        private set

    var teamNameInput by mutableStateOf("")
        private set

    // string resource id of the current error, null = no error
    var teamNameError by mutableStateOf<Int?>(null)
        private set

    // null = creating a new team, otherwise renaming this team
    var editingTeam by mutableStateOf<Team?>(null)
        private set

    init {
        loadTeams()
    }

    fun loadTeams() {
        teams = repository.getAllTeams()
    }

    fun openCreateDialog() {
        editingTeam = null
        teamNameInput = ""
        teamNameError = null
        showTeamDialog = true
    }

    fun openRenameDialog(team: Team) {
        editingTeam = team
        teamNameInput = team.name
        teamNameError = null
        showTeamDialog = true
    }

    fun onTeamNameChanged(newValue: String) {
        teamNameInput = newValue
        teamNameError = null   // clear error while typing
    }

    fun dismissTeamDialog() {
        showTeamDialog = false
    }

    // save button --> validate, then create or rename
    fun saveTeam() {
        val result = validateTeamName(teamNameInput)
        when (result) {
            TeamNameValidation.Valid -> {
                val name = teamNameInput.trim()
                val team = editingTeam
                if (team == null) addTeam(name) else renameTeam(team, name)
                showTeamDialog = false
            }
            TeamNameValidation.Empty,
            TeamNameValidation.TooLong,
            TeamNameValidation.Duplicate -> teamNameError = result.errorRes
        }
    }

    fun addTeam(name: String){
        repository.addTeam(Team(name = name.trim()))
        loadTeams()
    }
    fun renameTeam(team: Team, newName: String) {
        repository.updateTeam(team.copy(name = newName.trim()))
        loadTeams()
    }

    fun deleteTeam(team: Team) {
        repository.deleteTeam(team.id)
        loadTeams()
    }

    private fun validateTeamName(name: String): TeamNameValidation {
        val trimmed = name.trim()
        return when {
            trimmed.isEmpty() -> TeamNameValidation.Empty
            trimmed.length > 100 -> TeamNameValidation.TooLong
            teams.any { it.name.equals(trimmed, ignoreCase = true) && it.id != editingTeam?.id } ->
                TeamNameValidation.Duplicate
            else -> TeamNameValidation.Valid
        }
    }


}