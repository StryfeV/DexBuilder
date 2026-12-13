package com.example.finalprojectgroup1.data.model

// one pokemon on a team, with its level (1-100)
data class TeamMember(
    val name: String,
    val level: Int
)

// one user-made team -- stored in sqlite + synced to firestore
data class Team(
    val id: Long = 0,
    val name: String,
    val members: List<TeamMember> = emptyList()   // pokemon names, max 6
)