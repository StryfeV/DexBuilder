package com.example.finalprojectgroup1.data.dbHelpers

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteOpenHelper
import android.database.sqlite.SQLiteDatabase
import com.example.finalprojectgroup1.data.model.Team
import com.example.finalprojectgroup1.data.model.TeamMember


class TeamsDbHelper(context: Context):
        SQLiteOpenHelper(context, "teams", null, 2){

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL("""
            CREATE TABLE Teams(
               id INTEGER PRIMARY KEY AUTOINCREMENT,
                 name TEXT NOT NULL,
                 pokemon TEXT NOT NULL
            )
        """.trimIndent()
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, p1: Int, p2: Int){
        db?.execSQL("DROP TABLE IF EXISTS Teams")
        onCreate(db)
    }

    fun insertTeam(team: Team): Long{
        val values = ContentValues().apply {
            put("name", team.name)
            put("pokemon", team.members.joinToString(",") { "${it.name}:${it.level}" })
        }
        return writableDatabase.insert("Teams", null, values)
    }

    fun getAllTeams(): List<Team>{
        val teams = mutableListOf<Team>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM Teams", null)
        while(cursor.moveToNext()){
            teams.add(
                Team(
                    id = cursor.getLong(cursor.getColumnIndexOrThrow("id")),
                    name = cursor.getString(cursor.getColumnIndexOrThrow("name")),
                    members = cursor.getString(cursor.getColumnIndexOrThrow("pokemon"))
                        .split(",")
                        .filter { it.isNotBlank() }
                        .map { entry ->
                            val parts = entry.split(":")
                            TeamMember(
                                parts[0],
                                parts.getOrNull(1)?.toIntOrNull() ?: 1
                            )   // no level saved -> 1
                        }
                )
            )
        }
        cursor.close()
        db.close()
        return teams
    }

    fun updateTeam(team: Team): Int {
        val db = writableDatabase
        val values = ContentValues().apply {
            put("name", team.name)
            put("pokemon", team.members.joinToString(",") { "${it.name}:${it.level}" })
        }
        val rows = db.update("Teams", values, "id = ?", arrayOf(team.id.toString()))
        db.close()
        return rows
    }

    fun deleteTeam(id: Long){
        val db = writableDatabase
        db.delete("Teams", "id = ?", arrayOf(id.toString()))
        db.close()
    }
    fun getTeamById(id: Long): Team? {
        return getAllTeams().firstOrNull { it.id == id }
    }
}