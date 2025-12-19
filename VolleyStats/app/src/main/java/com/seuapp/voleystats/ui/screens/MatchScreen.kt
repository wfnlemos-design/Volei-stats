
package com.seuapp.voleystats.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.seuapp.voleystats.ui.components.PlayerChips
import com.seuapp.voleystats.ui.components.SkillGridAdvanced
import com.seuapp.voleystats.ui.components.RotationLaunchChips
import com.seuapp.voleystats.ui.components.RotationIndicator
import com.seuapp.voleystats.ui.components.MetricsList
import com.seuapp.voleystats.viewmodel.StatsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchScreen(vm: StatsViewModel, onExportCsv: (String) -> Unit) {
    val state by vm.state.collectAsState()
    val metrics by vm.metrics.collectAsState()
    Scaffold(topBar = { TopAppBar(title = { Text("VolleyStats • ${state.match?.opponent ?: "Adversário"}") }, actions = {
        RotationIndicator(current = state.rotation)
        Spacer(Modifier.width(8.dp))
        RotationLaunchChips(current = state.rotation, onChange = { vm.setRotationNumber(it) })
        Spacer(Modifier.width(8.dp))
        var setText by remember { mutableStateOf("") }
        OutlinedTextField(value = setText, onValueChange = { setText = it; vm.setSetNumber(it.toIntOrNull()) }, label = { Text("Set") }, singleLine = true, modifier = Modifier.width(90.dp))
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = { vm.undoLast() }) { Text("Desfazer") }
        Spacer(Modifier.width(8.dp))
        TextButton(onClick = { onExportCsv(com.seuapp.voleystats.util.CsvUtilsAdvanced.buildCsv(metrics)) }) { Text("Exportar CSV") }
    }) }) { padding ->
        Column(Modifier.padding(padding).padding(12.dp).verticalScroll(rememberScrollState())) {
            Text("Filtro por set:", style = MaterialTheme.typography.titleMedium)
            SetFilterRow(current = state.filterSet) { vm.setFilterSet(it) }
            Spacer(Modifier.height(8.dp))
            Text("Filtro por rotação:", style = MaterialTheme.typography.titleMedium)
            RotationFilterRow(current = state.filterRotation) { vm.setFilterRotation(it) }
            Spacer(Modifier.height(12.dp))
            Text("Selecione o atleta:", style = MaterialTheme.typography.titleMedium)
            PlayerChips(players = state.players, selectedId = state.selectedPlayerId) { vm.selectPlayer(it) }
            Spacer(Modifier.height(12.dp))
            Text("Lançar eventos:", style = MaterialTheme.typography.titleMedium)
            SkillGridAdvanced(onLog = { skill, outcome, rec, srv, atk, assist -> vm.logAdvanced(skill, outcome, rec, srv, atk, assist) }, enabled = state.selectedPlayerId != null)
            Spacer(Modifier.height(16.dp))
            Text("Métricas por atleta:", style = MaterialTheme.typography.titleMedium)
            MetricsList(metrics = metrics)
        }
    }
}

@Composable
private fun SetFilterRow(current: Int?, onChange: (Int?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = current == null, onClick = { onChange(null) }, label = { Text("Todos") })
        (1..5).forEach { s -> FilterChip(selected = current == s, onClick = { onChange(s) }, label = { Text("Set $s") }) }
    }
}
@Composable
private fun RotationFilterRow(current: Int?, onChange: (Int?) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(selected = current == null, onClick = { onChange(null) }, label = { Text("Todas") })
        (1..6).forEach { r -> FilterChip(selected = current == r, onClick = { onChange(r) }, label = { Text("R$r") }) }
    }
}
