package com.example.finalprojectgroup1.data.repository

import com.example.finalprojectgroup1.data.dbHelpers.TeamsDbHelper
import com.example.finalprojectgroup1.data.model.Team

// single place teams are saved -- sqlite now, firestore sync added later
class TeamRepository(private val dbHelper: TeamsDbHelper) {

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
}