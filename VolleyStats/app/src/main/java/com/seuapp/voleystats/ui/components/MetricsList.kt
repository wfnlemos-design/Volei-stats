
package com.seuapp.voleystats.ui.components

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.unit.dp
import com.seuapp.voleystats.viewmodel.PlayerMetrics

@Composable
fun MetricsList(metrics: List<PlayerMetrics>) { LazyColumn { items(metrics) { m -> MetricCard(m) } } }
@Composable
private fun MetricCard(m: PlayerMetrics) {
    Card { Column(modifier = Modifier.padding(12.dp)) {
        Text("${m.number} - ${m.playerName}", style = MaterialTheme.typography.titleMedium)
        Text("Ataque: Tent ${m.atkAttempts}, Kills ${m.atkKills}, Err ${m.atkErrors}, Bloq ${m.atkBlocks}")
        Text(" • K% ${fmt(m.atkKillPct)}%  • Ef ${fmt(m.atkEfficiency)}%")
        Text("Saque: Tent ${m.srvAttempts}, Ace ${m.srvAces}, Err ${m.srvErrors}, Reg ${m.srvRegular}")
        Text(" • Ace% ${fmt(m.srvAcePct)}%  • Err% ${fmt(m.srvErrorPct)}%  • Ef ${fmt(m.srvEfficiency)}%")
        Text("Recepção: Tent ${m.rcvAttempts}, Perf ${m.rcvPerf}, Pos ${m.rcvPos}, Neg ${m.rcvNeg}, Err ${m.rcvErr}")
        Text(" • Perf% ${fmt(m.rcvPerfPct)}%  • Índice ${fmt(m.rcvIndex)}%")
        Text("Defesa: Tent ${m.defAttempts}, Digs ${m.defDigs}, Err ${m.defErrors}")
        Text(" • Digs% ${fmt(m.defDigPct)}%")
        Text("Levantamento: Assist ${m.setAssists}  • Acertos ${m.setAcertos}  • Erros ${m.setErros}")
        Spacer(Modifier.height(4.dp))
    } }
}
private fun fmt(v: Double) = String.format("%.1f", v*100)
