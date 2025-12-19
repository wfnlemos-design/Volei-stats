
package com.seuapp.voleystats.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PlayerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(player: PlayerEntity): Long

    @Query("SELECT * FROM players ORDER BY number ASC")
    suspend fun getAll(): List<PlayerEntity>
}

@Dao
interface MatchDao {
    @Insert
    suspend fun insert(match: MatchEntity): Long

    @Query("SELECT * FROM matches ORDER BY dateMillis DESC LIMIT 1")
    suspend fun getLast(): MatchEntity?
}

@Dao
interface StatEventDao {
    @Insert
    suspend fun insert(event: StatEventEntity): Long

    @Query("DELETE FROM stat_events WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM stat_events WHERE matchId = :matchId ORDER BY timestamp DESC")
    suspend fun getEventsForMatch(matchId: Long): List<StatEventEntity>

    @Query(
        """
        SELECT
            p.id AS playerId,
            p.name AS playerName,
            p.number AS number,

            SUM(CASE WHEN e.skill='ATAQUE' AND e.attackType IS NOT NULL THEN 1 ELSE 0 END) AS ataqueTentativas,
            SUM(CASE WHEN e.skill='ATAQUE' AND e.attackType='PONTO' THEN 1 ELSE 0 END) AS ataqueKills,
            SUM(CASE WHEN e.skill='ATAQUE' AND (e.attackType='ERRO' OR e.attackType='BLOQUEADO') THEN 1 ELSE 0 END) AS ataqueErros,
            SUM(CASE WHEN e.skill='ATAQUE' AND e.attackType='BLOQUEADO' THEN 1 ELSE 0 END) AS ataqueBloqueios,

            SUM(CASE WHEN e.skill='SAQUE' AND e.serveType IS NOT NULL THEN 1 ELSE 0 END) AS saqueTentativas,
            SUM(CASE WHEN e.skill='SAQUE' AND e.serveType='ACE' THEN 1 ELSE 0 END) AS saqueAces,
            SUM(CASE WHEN e.skill='SAQUE' AND e.serveType='ERRO' THEN 1 ELSE 0 END) AS saqueErros,
            SUM(CASE WHEN e.skill='SAQUE' AND e.serveType='REGULAR' THEN 1 ELSE 0 END) AS saqueRegulares,

            SUM(CASE WHEN e.skill='MANCHE' AND e.receptionGrade IS NOT NULL THEN 1 ELSE 0 END) AS recepTentativas,
            SUM(CASE WHEN e.skill='MANCHE' AND e.receptionGrade='PERFEITA' THEN 1 ELSE 0 END) AS recepPerf,
            SUM(CASE WHEN e.skill='MANCHE' AND e.receptionGrade='POSITIVA' THEN 1 ELSE 0 END) AS recepPos,
            SUM(CASE WHEN e.skill='MANCHE' AND e.receptionGrade='NEGATIVA' THEN 1 ELSE 0 END) AS recepNeg,
            SUM(CASE WHEN e.skill='MANCHE' AND e.receptionGrade='ERRO' THEN 1 ELSE 0 END) AS recepErros,

            SUM(CASE WHEN e.skill='DEFESA' AND e.outcome IN ('ACERTO','ERRO') THEN 1 ELSE 0 END) AS defesaTentativas,
            SUM(CASE WHEN e.skill='DEFESA' AND e.outcome='ACERTO' THEN 1 ELSE 0 END) AS defesaDigs,
            SUM(CASE WHEN e.skill='DEFESA' AND e.outcome='ERRO' THEN 1 ELSE 0 END) AS defesaErros,

            SUM(CASE WHEN e.skill='LEVANTAMENTO' AND e.outcome='ACERTO' THEN 1 ELSE 0 END) AS levAcertos,
            SUM(CASE WHEN e.skill='LEVANTAMENTO' AND e.outcome='ERRO' THEN 1 ELSE 0 END) AS levErros,
            SUM(CASE WHEN e.skill='LEVANTAMENTO' AND IFNULL(e.setAssist,0)=1 THEN 1 ELSE 0 END) AS levAssists

        FROM players p
        LEFT JOIN stat_events e 
               ON e.playerId = p.id 
              AND e.matchId = :matchId
              AND (:setFilter IS NULL OR e.setNumber = :setFilter)
              AND (:rotationFilter IS NULL OR e.rotation = :rotationFilter)
        GROUP BY p.id, p.name, p.number
        ORDER BY p.number ASC, p.name ASC
        """
    )
    suspend fun aggregateAdvancedByPlayer(
        matchId: Long,
        setFilter: Int?,
        rotationFilter: Int?
    ): List<PlayerAdvancedAggregated>
}

// DTO para agregado avançado

data class PlayerAdvancedAggregated(
    val playerId: Long,
    val playerName: String,
    val number: Int,

    val ataqueTentativas: Int,
    val ataqueKills: Int,
    val ataqueErros: Int,
    val ataqueBloqueios: Int,

    val saqueTentativas: Int,
    val saqueAces: Int,
    val saqueErros: Int,
    val saqueRegulares: Int,

    val recepTentativas: Int,
    val recepPerf: Int,
    val recepPos: Int,
    val recepNeg: Int,
    val recepErros: Int,

    val defesaTentativas: Int,
    val defesaDigs: Int,
    val defesaErros: Int,

    val levAcertos: Int,
    val levErros: Int,
    val levAssists: Int
)
