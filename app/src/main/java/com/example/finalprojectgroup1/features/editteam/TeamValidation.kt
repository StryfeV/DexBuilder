package com.example.finalprojectgroup1.features.editteam

import com.example.finalprojectgroup1.data.model.Team

// result of trying to add a pokemon to a team
sealed class AddMemberValidation {
    object Valid : AddMemberValidation()
    object EmptyName : AddMemberValidation()
    object InvalidLevel : AddMemberValidation()
    data class TeamFull(val pokemonName: String) : AddMemberValidation()
    data class AlreadyOnTeam(val pokemonName: String) : AddMemberValidation()
}

// shared rules for adding a pokemon to a team -- used by Edit Team and the details page's Add To Team
const val MAX_TEAM_SIZE = 6

fun validateAddMember(team: Team, pokemonName: String, level: Int?): AddMemberValidation {
    val name = pokemonName.trim().lowercase()
    return when {
        name.isEmpty() -> AddMemberValidation.EmptyName
        level == null || level !in 1..100 -> AddMemberValidation.InvalidLevel
        team.members.size >= MAX_TEAM_SIZE -> AddMemberValidation.TeamFull(name)
        team.members.any { it.name == name } -> AddMemberValidation.AlreadyOnTeam(name)
        else -> AddMemberValidation.Valid
    }
}