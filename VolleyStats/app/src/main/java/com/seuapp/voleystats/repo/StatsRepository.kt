
package com.seuapp.voleystats.repo

import com.seuapp.voleystats.data.*

class StatsRepository(
    private val playerDao: PlayerDao,
    private val matchDao: MatchDao,
    private val eventDao: StatEventDao
) {
    suspend fun ensureMatch(opponent: String? = null): MatchEntity {
        val last = matchDao.getLast()
        return last ?: MatchEntity(opponent = opponent ?: "Adversário").also {
            val id = matchDao.insert(it)
            return it.copy(id = id)
        }
    }

    suspend fun addPlayer(number: Int, name: String): PlayerEntity {
        val id = playerDao.insert(PlayerEntity(number = number, name = name))
        return PlayerEntity(id = id, number = number, name = name)
    }

    suspend fun getPlayers(): List<PlayerEntity> = playerDao.getAll()

    suspend fun logEventAdvanced(
        matchId: Long,
        playerId: Long,
        skill: Skill,
        outcome: Outcome,
        setNumber: Int?,
        receptionGrade: ReceptionGrade? = null,
        serveType: ServeType? = null,
        attackType: AttackType? = null,
        setAssist: Boolean? = null,
        rotation: Int? = null
    ): StatEventEntity {
        val id = eventDao.insert(
            StatEventEntity(
                matchId = matchId, playerId = playerId, skill = skill, outcome = outcome,
                setNumber = setNumber, rotation = rotation,
                receptionGrade = receptionGrade, serveType = serveType,
                attackType = attackType, setAssist = setAssist
            )
        )
        return StatEventEntity(
            id = id, matchId = matchId, playerId = playerId, skill = skill, outcome = outcome,
            setNumber = setNumber, rotation = rotation,
            receptionGrade = receptionGrade, serveType = serveType,
            attackType = attackType, setAssist = setAssist
        )
    }

    suspend fun deleteEvent(id: Long) = eventDao.deleteById(id)

    suspend fun getEvents(matchId: Long): List<StatEventEntity> = eventDao.getEventsForMatch(matchId)

    suspend fun aggregateAdvanced(matchId: Long, setFilter: Int?, rotationFilter: Int?): List<PlayerAdvancedAggregated> =
        eventDao.aggregateAdvancedByPlayer(matchId, setFilter, rotationFilter)
}
