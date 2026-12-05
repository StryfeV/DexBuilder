package com.example.finalprojectgroup1.data.model

// one user-made team -- stored in sqlite + synced to firestore
data class Team(
    val id: Long = 0,
    val name: String,
    val pokemon: List<String> = emptyList()   // pokemon names, max 6
)