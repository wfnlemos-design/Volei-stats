
package com.seuapp.voleystats.ui.screens

import android.graphics.Color
import android.view.ViewGroup
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.seuapp.voleystats.util.ChartsUtils
import com.seuapp.voleystats.viewmodel.StatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChartsScreen(vm: StatsViewModel) {
    val metrics by vm.metrics.collectAsState()
    val state by vm.state.collectAsState()
    var selectedChart by remember { mutableStateOf(ChartType.ATTACK_KPCT) }
    var selectedPlayerIndex by remember { mutableStateOf(-1) }

    Scaffold(topBar = { TopAppBar(title = { Text("Gráficos de Desempenho") }) }) { padding ->
        Column(Modifier.padding(padding).padding(12.dp)) {
            Text("Filtro por set:", style = MaterialTheme.typography.titleSmall)
            SetFilterRow(current = state.filterSet) { vm.setFilterSet(it) }
            Spacer(Modifier.height(8.dp))
            Text("Filtro por rotação:", style = MaterialTheme.typography.titleSmall)
            RotationFilterRow(current = state.filterRotation) { vm.setFilterRotation(it) }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = selectedChart == ChartType.ATTACK_KPCT, onClick = { selectedChart = ChartType.ATTACK_KPCT }, label = { Text("K% Ataque") })
                FilterChip(selected = selectedChart == ChartType.ATTACK_EFF, onClick = { selectedChart = ChartType.ATTACK_EFF }, label = { Text("Ef. Ataque") })
                FilterChip(selected = selectedChart == ChartType.SERVE_ACE, onClick = { selectedChart = ChartType.SERVE_ACE }, label = { Text("Ace% Saque") })
                FilterChip(selected = selectedChart == ChartType.RECEPTION_PERF, onClick = { selectedChart = ChartType.RECEPTION_PERF }, label = { Text("Perf% Recepção") })
                FilterChip(selected = selectedChart == ChartType.DEFENSE_DIG, onClick = { selectedChart = ChartType.DEFENSE_DIG }, label = { Text("Digs% Defesa") })
            }
            Spacer(Modifier.height(8.dp))
            BarChartCompose(metrics = metrics, chartType = selectedChart)
            Spacer(Modifier.height(16.dp))
            Text("Pizza de Recepção (equipe/atleta)", style = MaterialTheme.typography.titleSmall)
            PlayerSelector(metrics.size, selectedPlayerIndex) { selectedPlayerIndex = it }
            Spacer(Modifier.height(8.dp))
            PieChartCompose(metricsSize = metrics.size, metrics = metrics, selectedPlayerIndex = selectedPlayerIndex)
        }
    }
}

enum class ChartType { ATTACK_KPCT, ATTACK_EFF, SERVE_ACE, RECEPTION_PERF, DEFENSE_DIG }

@Composable
private fun PlayerSelector(count: Int, selectedIndex: Int, onSelect: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AssistChip(onClick = { onSelect(-1) }, label = { Text("Equipe") })
        repeat(count) { idx -> AssistChip(onClick = { onSelect(idx) }, label = { Text("Atleta #${idx+1}") }) }
    }
}

@Composable
private fun BarChartCompose(metrics: List<com.seuapp.voleystats.viewmodel.PlayerMetrics>, chartType: ChartType) {
    val (entries, labels) = when (chartType) {
        ChartType.ATTACK_KPCT -> ChartsUtils.toBarEntriesPercentage(metrics) { it.atkKillPct }
        ChartType.ATTACK_EFF -> ChartsUtils.toBarEntriesPercentage(metrics) { it.atkEfficiency }
        ChartType.SERVE_ACE -> ChartsUtils.toBarEntriesPercentage(metrics) { it.srvAcePct }
        ChartType.RECEPTION_PERF -> ChartsUtils.toBarEntriesPercentage(metrics) { it.rcvPerfPct }
        ChartType.DEFENSE_DIG -> ChartsUtils.toBarEntriesPercentage(metrics) { it.defDigPct }
    }
    AndroidView(factory = { ctx -> BarChart(ctx).apply {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600)
        description = Description().apply { text = "" }
        legend.isEnabled = false
        axisRight.isEnabled = false
        xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        xAxis.granularity = 1f
    } }, update = { chart ->
        val ds = BarDataSet(entries, "").apply {
            color = Color.parseColor("#4CAF50")
            valueTextColor = Color.BLACK
            valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getBarLabel(e: com.github.mikephil.charting.data.BarEntry?): String = if (e != null) String.format("%.1f%%", e.y) else ""
            }
        }
        chart.data = BarData(ds).apply { barWidth = 0.9f }
        chart.invalidate()
    })
}

@Composable
private fun PieChartCompose(metricsSize: Int, metrics: List<com.seuapp.voleystats.viewmodel.PlayerMetrics>, selectedPlayerIndex: Int) {
    val entries = if (selectedPlayerIndex < 0) ChartsUtils.teamReceptionPie(metrics) else ChartsUtils.playerReceptionPie(metrics[selectedPlayerIndex])
    AndroidView(factory = { ctx -> PieChart(ctx).apply {
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600)
        description = Description().apply { text = "" }
        legend.orientation = Legend.LegendOrientation.HORIZONTAL
        legend.isEnabled = true
        setUsePercentValues(false)
    } }, update = { chart ->
        val set = PieDataSet(entries, "Recepção").apply {
            colors = listOf(Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"), Color.parseColor("#FFC107"), Color.parseColor("#F44336"))
            valueTextColor = Color.BLACK
        }
        chart.data = PieData(set)
        chart.invalidate()
    })
}
