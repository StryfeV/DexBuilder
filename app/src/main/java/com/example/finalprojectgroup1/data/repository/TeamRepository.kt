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
        // TODO: also save to firestore
        return id
    }

    fun updateTeam(team: Team) {
        dbHelper.updateTeam(team)
        // TODO: also update in firestore
    }

    fun deleteTeam(id: Long) {
        dbHelper.deleteTeam(id)
        // TODO: also delete from firestore
    }

    fun getTeamById(id: Long): Team? = dbHelper.getTeamById(id)
}