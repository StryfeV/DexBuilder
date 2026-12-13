package com.example.finalprojectgroup1.features.editteam

import android.app.Application
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.AndroidViewModel
import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.Team
import com.example.finalprojectgroup1.data.repository.TeamRepository
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.finalprojectgroup1.data.model.TeamMember

class EditTeamViewModel(application: Application) : AndroidViewModel(application){

    private val repository = TeamRepository(TeamsDbHelper(application))

    var team by mutableStateOf<Team?>(null)
        private set

    var teamNameInput by mutableStateOf("")
        private set
    var members by mutableStateOf<List<TeamMember>>(emptyList())
        private set
    var pokemonInput by mutableStateOf("")
        private set

    var levelInput by mutableStateOf("")
        private set
    var addMemberError by mutableStateOf<AddMemberValidation?>(null)
        private set


    fun loadTeam(id: Long){
        val loaded = repository.getTeamById(id) ?: return
        team = loaded
        teamNameInput = loaded.name
        members = loaded.members
    }

    fun onPokemonInputChanged(newValue : String){
        pokemonInput = newValue
        addMemberError = null
    }

    fun onLevelInputChanged(newValue: String){
        levelInput =  newValue
        addMemberError = null
    }

    fun onTeamNameChanged(newValue: String) {
        teamNameInput = newValue
    }

    fun addMember() {
        val current = team ?: return
        val result = validateAddMember(current.copy(members = members), pokemonInput, levelInput.toIntOrNull())

        if (result == AddMemberValidation.Valid){
            members = members + TeamMember(pokemonInput.trim().lowercase(), levelInput.toInt())
            pokemonInput = ""
            levelInput = ""
            addMemberError = null
        } else {
            addMemberError = result
        }
    }



    fun removeMember(member : TeamMember){
        members = members - member
    }

    fun saveTeam(){
        val current = team ?: return
        repository.updateTeam(current.copy(name = teamNameInput.trim(), members = members))
    }
}
