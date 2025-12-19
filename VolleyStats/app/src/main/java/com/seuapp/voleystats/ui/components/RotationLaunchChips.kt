
package com.seuapp.voleystats.ui.components

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable

@Composable
fun RotationLaunchChips(current: Int?, onChange: (Int?) -> Unit) {
    Row {
        FilterChip(selected = current == null, onClick = { onChange(null) }, label = { Text("Sem rotação") })
        (1..6).forEach { r -> FilterChip(selected = current == r, onClick = { onChange(r) }, label = { Text("R$r") }) }
    }
}
