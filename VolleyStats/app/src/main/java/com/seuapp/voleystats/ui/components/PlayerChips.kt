
package com.seuapp.voleystats.ui.components

import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.seuapp.voleystats.data.PlayerEntity

@Composable
fun PlayerChips(players: List<PlayerEntity>, selectedId: Long?, onSelect: (Long) -> Unit) {
    LazyRow { items(players) { p -> AssistChip(onClick = { onSelect(p.id) }, label = { Text("${p.number} - ${p.name}") }, colors = AssistChipDefaults.assistChipColors()) } }
}
