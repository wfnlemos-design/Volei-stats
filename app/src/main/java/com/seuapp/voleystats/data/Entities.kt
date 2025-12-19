
package com.seuapp.voleystats.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "players")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val number: Int,
    val name: String
)

@Entity(tableName = "matches")
data class MatchEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val opponent: String,
    val dateMillis: Long = System.currentTimeMillis(),
    val notes: String? = null
)

@Entity(tableName = "stat_events")
data class StatEventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val matchId: Long,
    val playerId: Long,
    val skill: Skill,
    val outcome: Outcome,
    val setNumber: Int? = null,
    val rotation: Int? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val receptionGrade: ReceptionGrade? = null,
    val serveType: ServeType? = null,
    val attackType: AttackType? = null,
    val setAssist: Boolean? = null
)
