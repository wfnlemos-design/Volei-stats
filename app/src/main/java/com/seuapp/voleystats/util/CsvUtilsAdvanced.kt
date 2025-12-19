
package com.seuapp.voleystats.util

import com.seuapp.voleystats.viewmodel.PlayerMetrics

object CsvUtilsAdvanced {
    fun buildCsv(metrics: List<PlayerMetrics>): String {
        val header = listOf(
            "Número","Atleta",
            "Atk Tent","Atk Kills","Atk Erros","Atk Bloq","Atk K%","Atk Ef%",
            "Srv Tent","Srv Ace","Srv Erro","Srv Reg","Srv Ace%","Srv Err%","Srv Ef%",
            "Rec Tent","Rec Perf","Rec Pos","Rec Neg","Rec Err","Rec Perf%","Rec Índice%",
            "Def Tent","Def Digs","Def Err","Def Digs%",
            "Lev Assists","Lev Acertos","Lev Erros"
        ).joinToString(",")
        val rows = metrics.map { m ->
            listOf(
                m.number, m.playerName,
                m.atkAttempts, m.atkKills, m.atkErrors, m.atkBlocks, pct(m.atkKillPct), pct(m.atkEfficiency),
                m.srvAttempts, m.srvAces, m.srvErrors, m.srvRegular, pct(m.srvAcePct), pct(m.srvErrorPct), pct(m.srvEfficiency),
                m.rcvAttempts, m.rcvPerf, m.rcvPos, m.rcvNeg, m.rcvErr, pct(m.rcvPerfPct), pct(m.rcvIndex),
                m.defAttempts, m.defDigs, m.defErrors, pct(m.defDigPct),
                m.setAssists, m.setAcertos, m.setErros
            ).joinToString(",")
        }
        return (sequenceOf(header) + rows).joinToString("
")
    }
    private fun pct(v: Double): String = String.format("%.1f", v * 100.0)
}
