
package com.seuapp.voleystats.ui.xml

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.viewModels
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.seuapp.voleystats.databinding.ActivityMainXmlBinding
import com.seuapp.voleystats.util.CsvUtilsAdvanced
import com.seuapp.voleystats.viewmodel.StatsViewModel
import kotlinx.coroutines.launch

class MainActivityXml : ComponentActivity() {
    private lateinit var b: ActivityMainXmlBinding
    private val vm: StatsViewModel by viewModels()
    private lateinit var playerAdapter: PlayerAdapter
    private lateinit var metricsAdapter: MetricsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainXmlBinding.inflate(layoutInflater)
        setContentView(b.root)
        setSupportActionBar(b.toolbar)

        playerAdapter = PlayerAdapter(emptyList(), null) { id -> vm.selectPlayer(id) }
        b.rvPlayers.layoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        b.rvPlayers.adapter = playerAdapter

        metricsAdapter = MetricsAdapter(emptyList())
        b.rvStats.layoutManager = LinearLayoutManager(this)
        b.rvStats.adapter = metricsAdapter

        b.etSet.doOnTextChanged { text, _, _, _ -> vm.setSetNumber(text?.toString()?.toIntOrNull()) }
        setupRotationLaunchChips()
        setupSetFilterChips()
        setupRotationFilterChips()

        b.btnUndo.setOnClickListener { vm.undoLast() }
        b.btnExport.setOnClickListener {
            val csv = CsvUtilsAdvanced.buildCsv(vm.metrics.value)
            val file = kotlin.io.path.createTempFile(directory = cacheDir.toPath(), suffix = "estatisticas_partida.csv").toFile()
            file.writeText(csv, Charsets.UTF_8)
            val uri = FileProvider.getUriForFile(this, "${packageName}.fileprovider", file)
            val share = Intent(Intent.ACTION_SEND).apply {
                type = "text/csv"
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(share, "Exportar estatísticas"))
        }

        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.metrics.collect { metrics -> metricsAdapter.submitData(metrics) } } }
        lifecycleScope.launch { repeatOnLifecycle(Lifecycle.State.STARTED) { vm.state.collect { st -> b.toolbar.title = "VolleyStats • ${st.match?.opponent ?: "Adversário"}"; playerAdapter.submitData(st.players, st.selectedPlayerId); updateRotationIndicator(st.rotation) } } }
    }

    private fun setupRotationLaunchChips() {
        b.chipRotNoneLaunch.isChecked = true
        vm.setRotationNumber(null)
        b.chipRotNoneLaunch.setOnClickListener { vm.setRotationNumber(null) }
        b.chipRot1Launch.setOnClickListener { vm.setRotationNumber(1) }
        b.chipRot2Launch.setOnClickListener { vm.setRotationNumber(2) }
        b.chipRot3Launch.setOnClickListener { vm.setRotationNumber(3) }
        b.chipRot4Launch.setOnClickListener { vm.setRotationNumber(4) }
        b.chipRot5Launch.setOnClickListener { vm.setRotationNumber(5) }
        b.chipRot6Launch.setOnClickListener { vm.setRotationNumber(6) }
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

    private fun updateRotationIndicator(rot: Int?) {
        val label = when (rot) { null -> "Sem rotação"; 1->"R1";2->"R2";3->"R3";4->"R4";5->"R5";6->"R6"; else -> "Sem rotação" }
        b.chipRotationIndicator.text = "Rotação: $label"
        val color = when (rot) { null -> Color.parseColor("#9E9E9E"); 1->Color.parseColor("#F44336"); 2->Color.parseColor("#E91E63"); 3->Color.parseColor("#9C27B0"); 4->Color.parseColor("#3F51B5"); 5->Color.parseColor("#009688"); 6->Color.parseColor("#FF9800"); else -> Color.parseColor("#9E9E9E") }
        b.chipRotationIndicator.setChipBackgroundColor(android.content.res.ColorStateList.valueOf(color))
        b.chipRotationIndicator.setTextColor(Color.WHITE)
    }
}
