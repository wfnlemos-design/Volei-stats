
package com.seuapp.voleystats.util

import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieEntry
import com.seuapp.voleystats.viewmodel.PlayerMetrics

object ChartsUtils {
    fun toBarEntriesPercentage(metrics: List<PlayerMetrics>, selector: (PlayerMetrics) -> Double): Pair<List<BarEntry>, List<String>> {
        val entries = metrics.mapIndexed { idx, m -> BarEntry(idx.toFloat(), (selector(m) * 100f)) }
        val labels = metrics.map { "${it.number} ${shortName(it.playerName)}" }
        return entries to labels
    }
    private fun shortName(name: String): String {
        val parts = name.split(" ")
        return if (parts.size > 1) "${parts.first()} ${parts.last().first()}." else name
    }
    fun teamReceptionPie(metrics: List<PlayerMetrics>): List<PieEntry> {
        val perf = metrics.sumOf { it.rcvPerf }
        val pos = metrics.sumOf { it.rcvPos }
        val neg = metrics.sumOf { it.rcvNeg }
        val err = metrics.sumOf { it.rcvErr }
        return listOf(
            PieEntry(perf.toFloat(), "Perfeita"),
            PieEntry(pos.toFloat(), "Positiva"),
            PieEntry(neg.toFloat(), "Negativa"),
            PieEntry(err.toFloat(), "Erro")
        ).filter { it.value > 0f }
    }
    fun playerReceptionPie(m: PlayerMetrics): List<PieEntry> = listOf(
        PieEntry(m.rcvPerf.toFloat(), "Perfeita"),
        PieEntry(m.rcvPos.toFloat(), "Positiva"),
        PieEntry(m.rcvNeg.toFloat(), "Negativa"),
        PieEntry(m.rcvErr.toFloat(), "Erro")
    ).filter { it.value > 0f }
}
