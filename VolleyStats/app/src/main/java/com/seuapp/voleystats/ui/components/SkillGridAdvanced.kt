
package com.seuapp.voleystats.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.layout.Arrangement
import com.seuapp.voleystats.data.*

@Composable
fun SkillGridAdvanced(onLog: (Skill, Outcome, ReceptionGrade?, ServeType?, AttackType?, Boolean?) -> Unit, enabled: Boolean) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Recepção (Manchete)", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = enabled, onClick = { onLog(Skill.MANCHE, Outcome.ACERTO, ReceptionGrade.PERFEITA, null, null, null) }) { Text("Perfeita") }
            Button(enabled = enabled, onClick = { onLog(Skill.MANCHE, Outcome.ACERTO, ReceptionGrade.POSITIVA, null, null, null) }) { Text("Positiva") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.MANCHE, Outcome.NEUTRO, ReceptionGrade.NEGATIVA, null, null, null) }) { Text("Negativa") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.MANCHE, Outcome.ERRO, ReceptionGrade.ERRO, null, null, null) }) { Text("Erro") }
        }
        Text("Saque", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = enabled, onClick = { onLog(Skill.SAQUE, Outcome.ACERTO, null, ServeType.ACE, null, null) }) { Text("Ace") }
            Button(enabled = enabled, onClick = { onLog(Skill.SAQUE, Outcome.ACERTO, null, ServeType.REGULAR, null, null) }) { Text("Dentro") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.SAQUE, Outcome.ERRO, null, ServeType.ERRO, null, null) }) { Text("Erro") }
        }
        Text("Ataque", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = enabled, onClick = { onLog(Skill.ATAQUE, Outcome.ACERTO, null, null, AttackType.PONTO, null) }) { Text("Ponto") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.ATAQUE, Outcome.ERRO, null, null, AttackType.BLOQUEADO, null) }) { Text("Bloqueado") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.ATAQUE, Outcome.ERRO, null, null, AttackType.ERRO, null) }) { Text("Erro") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.ATAQUE, Outcome.NEUTRO, null, null, AttackType.CONTINUA, null) }) { Text("Continua") }
        }
        Text("Levantamento", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = enabled, onClick = { onLog(Skill.LEVANTAMENTO, Outcome.ACERTO, null, null, null, false) }) { Text("Acerto") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.LEVANTAMENTO, Outcome.ERRO, null, null, null, false) }) { Text("Erro") }
            Button(enabled = enabled, onClick = { onLog(Skill.LEVANTAMENTO, Outcome.ACERTO, null, null, null, true) }) { Text("Assistência") }
        }
        Text("Defesa", style = MaterialTheme.typography.titleSmall)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(enabled = enabled, onClick = { onLog(Skill.DEFESA, Outcome.ACERTO, null, null, null, null) }) { Text("Dig") }
            OutlinedButton(enabled = enabled, onClick = { onLog(Skill.DEFESA, Outcome.ERRO, null, null, null, null) }) { Text("Erro") }
        }
    }
}
