
package com.seuapp.voleystats.ui.xml

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.chip.Chip
import com.seuapp.voleystats.data.PlayerEntity
import com.seuapp.voleystats.R

class PlayerAdapter(
    private var items: List<PlayerEntity>,
    private var selectedId: Long?,
    private val onSelect: (Long) -> Unit
) : RecyclerView.Adapter<PlayerAdapter.VH>() {
    class VH(val chip: Chip) : RecyclerView.ViewHolder(chip)
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val chip = LayoutInflater.from(parent.context).inflate(R.layout.item_player_chip, parent, false) as Chip
        return VH(chip)
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val p = items[position]
        holder.chip.text = "${p.number} - ${p.name}"
        holder.chip.isChecked = (selectedId == p.id)
        holder.chip.setOnClickListener { onSelect(p.id) }
    }
    override fun getItemCount() = items.size
    fun submitData(newItems: List<PlayerEntity>, selId: Long?) { items = newItems; selectedId = selId; notifyDataSetChanged() }
}
