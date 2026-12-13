package com.example.finalprojectgroup1.data.repository

import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.Team
import com.google.firebase.firestore.FirebaseFirestore

// single place teams are saved -- sqlite now, firestore sync added later
class TeamRepository(private val dbHelper: TeamsDbHelper) {
    private val firestore = FirebaseFirestore.getInstance().collection("teams")
    fun getAllTeams(): List<Team> = dbHelper.getAllTeams()

    fun addTeam(team: Team): Long {
        val id = dbHelper.insertTeam(team)
        syncToFirestore(team.copy(id = id))
        return id
    }

    fun updateTeam(team: Team) {
        dbHelper.updateTeam(team)
        syncToFirestore(team)
    }

    fun deleteTeam(id: Long) {
        dbHelper.deleteTeam(id)
        firestore.document(id.toString()).delete()
    }
    fun getTeamById(id: Long): Team? = dbHelper.getTeamById(id)

    private fun syncToFirestore(team: Team){
        val data = mapOf(
            "name" to team.name,
            "members" to team.members.map { mapOf("name" to it.name, "level" to it.level)}
        )
        firestore.document(team.id.toString()).set(data)
    }
}