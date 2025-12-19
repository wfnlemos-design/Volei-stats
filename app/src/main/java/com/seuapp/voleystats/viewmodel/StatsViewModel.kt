
package com.seuapp.voleystats.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seuapp.voleystats.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

private fun safeDiv(n: Int, d: Int): Double = if (d == 0) 0.0 else n.toDouble() / d.toDouble()

data class UiState(
    val match: MatchEntity? = null,
    val players: List<PlayerEntity> = emptyList(),
    val selectedPlayerId: Long? = null,
    val setNumber: Int? = null,
    val rotation: Int? = null,
    val filterSet: Int? = null,
    val filterRotation: Int? = null,
    val lastEvent: StatEventEntity? = null,
    val aggregated: List<PlayerAggregated> = emptyList()
)

data class PlayerMetrics(
    val number: Int,
    val playerName: String,
    val atkAttempts: Int, val atkKills: Int, val atkErrors: Int, val atkBlocks: Int,
    val atkKillPct: Double, val atkEfficiency: Double,
    val srvAttempts: Int, val srvAces: Int, val srvErrors: Int, val srvRegular: Int,
    val srvAcePct: Double, val srvErrorPct: Double, val srvEfficiency: Double,
    val rcvAttempts: Int, val rcvPerf: Int, val rcvPos: Int, val rcvNeg: Int, val rcvErr: Int,
    val rcvPerfPct: Double, val rcvIndex: Double,
    val defAttempts: Int, val defDigs: Int, val defErrors: Int, val defDigPct: Double,
    val setAcertos: Int, val setErros: Int, val setAssists: Int
)

class StatsViewModel(app: Application) : AndroidViewModel(app) {
    private val db = AppDatabase.get(app)
    private val repo = com.seuapp.voleystats.repo.StatsRepository(db.playerDao(), db.matchDao(), db.statEventDao())

    private val _state = MutableStateFlow(UiState())
    val state: StateFlow<UiState> = _state

    private val _metrics = MutableStateFlow<List<PlayerMetrics>>(emptyList())
    val metrics: StateFlow<List<PlayerMetrics>> = _metrics

    init {
        viewModelScope.launch {
            val match = repo.ensureMatch()
            val players = repo.getPlayers()
            _state.value = _state.value.copy(match = match, players = players)
            addDefaultPlayersIfEmpty()
            refreshAggregated()
        }
    }

    fun addDefaultPlayersIfEmpty() = viewModelScope.launch {
        if (_state.value.players.isEmpty()) {
            val defaults = listOf(
                1 to "Levantador",
                2 to "Oposto",
                3 to "Ponteiro 1",
                4 to "Ponteiro 2",
                5 to "Central 1",
                6 to "Central 2",
                7 to "Líbero"
            )
            defaults.forEach { (num, name) -> repo.addPlayer(num, name) }
            _state.value = _state.value.copy(players = repo.getPlayers())
            refreshAggregated()
        }
    }

    fun selectPlayer(id: Long) { _state.value = _state.value.copy(selectedPlayerId = id) }
    fun setSetNumber(set: Int?) { _state.value = _state.value.copy(setNumber = set) }
    fun setRotationNumber(rot: Int?) { _state.value = _state.value.copy(rotation = rot?.takeIf { it in 1..6 }) }
    fun setFilterSet(set: Int?) { _state.value = _state.value.copy(filterSet = set); refreshAggregated() }
    fun setFilterRotation(rot: Int?) { _state.value = _state.value.copy(filterRotation = rot?.takeIf { it in 1..6 }); refreshAggregated() }

    fun logAdvanced(
        skill: Skill,
        outcome: Outcome,
        receptionGrade: ReceptionGrade? = null,
        serveType: ServeType? = null,
        attackType: AttackType? = null,
        setAssist: Boolean? = null
    ) = viewModelScope.launch {
        val st = _state.value
        val matchId = st.match?.id ?: return@launch
        val playerId = st.selectedPlayerId ?: return@launch
        val event = repo.logEventAdvanced(
            matchId, playerId, skill, outcome, st.setNumber,
            receptionGrade, serveType, attackType, setAssist, st.rotation
        )
        _state.value = _state.value.copy(lastEvent = event)
        refreshAggregated()
    }

    fun undoLast() = viewModelScope.launch {
        val last = _state.value.lastEvent ?: return@launch
        repo.deleteEvent(last.id)
        _state.value = _state.value.copy(lastEvent = null)
        refreshAggregated()
    }

    fun refreshAggregated() = viewModelScope.launch {
        val st = _state.value
        val matchId = st.match?.id ?: return@launch
        val base = repo.aggregateAdvanced(matchId, st.filterSet, st.filterRotation)
        val metrics = base.map { a ->
            val atkKillPct = safeDiv(a.ataqueKills, a.ataqueTentativas)
            val atkEfficiency = safeDiv(a.ataqueKills - a.ataqueErros, a.ataqueTentativas)
            val srvAcePct = safeDiv(a.saqueAces, a.saqueTentativas)
            val srvErrorPct = safeDiv(a.saqueErros, a.saqueTentativas)
            val srvEfficiency = safeDiv(a.saqueAces - a.saqueErros, a.saqueTentativas)
            val rcvPerfPct = safeDiv(a.recepPerf, a.recepTentativas)
            val rcvIndex = if (a.recepTentativas == 0) 0.0 else (3.0*a.recepPerf + 2.0*a.recepPos + 1.0*a.recepNeg)/(3.0*a.recepTentativas)
            val defDigPct = safeDiv(a.defesaDigs, a.defesaTentativas)
            PlayerMetrics(
                number = a.number, playerName = a.playerName,
                atkAttempts = a.ataqueTentativas, atkKills = a.ataqueKills, atkErrors = a.ataqueErros, atkBlocks = a.ataqueBloqueios,
                atkKillPct = atkKillPct, atkEfficiency = atkEfficiency,
                srvAttempts = a.saqueTentativas, srvAces = a.saqueAces, srvErrors = a.saqueErros, srvRegular = a.saqueRegulares,
                srvAcePct = srvAcePct, srvErrorPct = srvErrorPct, srvEfficiency = srvEfficiency,
                rcvAttempts = a.recepTentativas, rcvPerf = a.recepPerf, rcvPos = a.recepPos, rcvNeg = a.recepNeg, rcvErr = a.recepErros,
                rcvPerfPct = rcvPerfPct, rcvIndex = rcvIndex,
                defAttempts = a.defesaTentativas, defDigs = a.defesaDigs, defErrors = a.defesaErros, defDigPct = defDigPct,
                setAcertos = a.levAcertos, setErros = a.levErros, setAssists = a.levAssists
            )
        }
        _metrics.value = metrics
    }
}
