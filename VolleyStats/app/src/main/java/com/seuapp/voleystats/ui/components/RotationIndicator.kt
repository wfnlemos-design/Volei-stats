
package com.seuapp.voleystats.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color

@Composable
fun RotationIndicator(current: Int?) {
    val (label, targetColor) = when (current) {
        null -> "Sem rotação" to Color(0xFF9E9E9E)
        1 -> "R1" to Color(0xFFF44336)
        2 -> "R2" to Color(0xFFE91E63)
        3 -> "R3" to Color(0xFF9C27B0)
        4 -> "R4" to Color(0xFF3F51B5)
        5 -> "R5" to Color(0xFF009688)
        6 -> "R6" to Color(0xFFFF9800)
        else -> "Sem rotação" to Color(0xFF9E9E9E)
    }
    val bg by animateColorAsState(targetColor)
    AssistChip(onClick = {}, enabled = false, label = { Text("Rotação: $label") }, colors = AssistChipDefaults.assistChipColors(containerColor = bg, labelColor = Color.White, disabledContainerColor = bg, disabledLabelColor = Color.White))
}
