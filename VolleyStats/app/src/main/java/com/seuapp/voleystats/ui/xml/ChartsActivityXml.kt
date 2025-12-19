
package com.seuapp.voleystats.ui.xml

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.github.mikephil.charting.components.Description
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.seuapp.voleystats.databinding.ActivityChartsXmlBinding
import com.seuapp.voleystats.util.ChartsUtils
import com.seuapp.voleystats.viewmodel.PlayerMetrics
import com.seuapp.voleystats.viewmodel.StatsViewModel
import kotlinx.coroutines.launch

class ChartsActivityXml : ComponentActivity() {
    private lateinit var b: ActivityChartsXmlBinding
    private val vm: StatsViewModel by viewModels()
    private var metrics: List<PlayerMetrics> = emptyList()
    private var selectedChart: ChartType = ChartType.ATTACK_KPCT
    private var selectedPlayerIndex: Int = -1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityChartsXmlBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)

        b.barChart.description = Description().apply { text = "" }
        b.barChart.legend.isEnabled = false
        b.barChart.axisRight.isEnabled = false
        b.barChart.setDrawValueAboveBar(true)
        b.pieChart.description = Description().apply { text = "" }
        b.pieChart.legend.orientation = Legend.LegendOrientation.HORIZONTAL
        b.pieChart.legend.isEnabled = true
        b.pieChart.setUsePercentValues(false)

        setupSetFilterChips()
        setupRotationFilterChips()

        b.btnEquipe.setOnClickListener { selectedPlayerIndex = -1; renderPie() }
        b.btnProximoJog.setOnClickListener {
            selectedPlayerIndex = if (metrics.isEmpty()) -1 else (selectedPlayerIndex + 1) % metrics.size
            renderPie()
        }

        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.metrics.collect { data -> metrics = data; renderBar(); renderPie() } } }
    }

    private fun setupSetFilterChips() {
        b.chipTodos.isChecked = true
        b.chipTodos.setOnClickListener { vm.setFilterSet(null) }
        b.chipSet1.setOnClickListener { vm.setFilterSet(1) }
        b.chipSet2.setOnClickListener { vm.setFilterSet(2) }
        b.chipSet3.setOnClickListener { vm.setFilterSet(3) }
        b.chipSet4.setOnClickListener { vm.setFilterSet(4) }
        b.chipSet5.setOnClickListener { vm.setFilterSet(5) }
    }

    private fun setupRotationFilterChips() {
        b.chipRotTodas.isChecked = true
        b.chipRotTodas.setOnClickListener { vm.setFilterRotation(null) }
        b.chipRot1.setOnClickListener { vm.setFilterRotation(1) }
        b.chipRot2.setOnClickListener { vm.setFilterRotation(2) }
        b.chipRot3.setOnClickListener { vm.setFilterRotation(3) }
        b.chipRot4.setOnClickListener { vm.setFilterRotation(4) }
        b.chipRot5.setOnClickListener { vm.setFilterRotation(5) }
        b.chipRot6.setOnClickListener { vm.setFilterRotation(6) }
    }

    private fun renderBar() {
        if (metrics.isEmpty()) return
        val (entries, labels) = when (selectedChart) {
            ChartType.ATTACK_KPCT -> ChartsUtils.toBarEntriesPercentage(metrics) { it.atkKillPct }
            ChartType.ATTACK_EFF -> ChartsUtils.toBarEntriesPercentage(metrics) { it.atkEfficiency }
            ChartType.SERVE_ACE -> ChartsUtils.toBarEntriesPercentage(metrics) { it.srvAcePct }
            ChartType.RECEPTION_PERF -> ChartsUtils.toBarEntriesPercentage(metrics) { it.rcvPerfPct }
            ChartType.DEFENSE_DIG -> ChartsUtils.toBarEntriesPercentage(metrics) { it.defDigPct }
        }
        b.barChart.xAxis.valueFormatter = IndexAxisValueFormatter(labels)
        val ds = BarDataSet(entries, "").apply {
            color = Color.parseColor("#4CAF50")
            valueTextColor = Color.BLACK
            valueFormatter = object : com.github.mikephil.charting.formatter.ValueFormatter() {
                override fun getBarLabel(e: com.github.mikephil.charting.data.BarEntry?): String = if (e != null) String.format("%.1f%%", e.y) else ""
            }
        }
        b.barChart.data = BarData(ds).apply { barWidth = 0.9f }
        b.barChart.invalidate()
    }

    private fun renderPie() {
        if (metrics.isEmpty()) return
        val entries = if (selectedPlayerIndex < 0) ChartsUtils.teamReceptionPie(metrics) else ChartsUtils.playerReceptionPie(metrics[selectedPlayerIndex])
        val set = PieDataSet(entries, "Recepção").apply {
            colors = listOf(Color.parseColor("#4CAF50"), Color.parseColor("#2196F3"), Color.parseColor("#FFC107"), Color.parseColor("#F44336"))
            valueTextColor = Color.BLACK
        }
        b.pieChart.data = PieData(set)
        b.pieChart.invalidate()
    }

    enum class ChartType { ATTACK_KPCT, ATTACK_EFF, SERVE_ACE, RECEPTION_PERF, DEFENSE_DIG }
}
