
package com.seuapp.voleystats.ui.xml

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.seuapp.voleystats.viewmodel.PlayerMetrics

class MetricsAdapter(private var items: List<PlayerMetrics>) : RecyclerView.Adapter<MetricsAdapter.VH>() {
    class VH(val v: android.view.View) : RecyclerView.ViewHolder(v) { val tv: TextView = v.findViewById(android.R.id.text1) }
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(android.R.layout.simple_list_item_1, parent, false)
        return VH(v)
    }
    override fun onBindViewHolder(holder: VH, position: Int) {
        val m = items[position]
        holder.tv.text = "${m.number} - ${m.playerName}
" +
            "Atk: tent ${m.atkAttempts} | kills ${m.atkKills} | err ${m.atkErrors} | bloq ${m.atkBlocks} | K% ${fmt(m.atkKillPct)}% | Ef ${fmt(m.atkEfficiency)}%
" +
            "Srv: tent ${m.srvAttempts} | ace ${m.srvAces} | err ${m.srvErrors} | Ace% ${fmt(m.srvAcePct)}% | Err% ${fmt(m.srvErrorPct)}% | Ef ${fmt(m.srvEfficiency)}%
" +
            "Rec: tent ${m.rcvAttempts} | perf ${m.rcvPerf} | pos ${m.rcvPos} | neg ${m.rcvNeg} | err ${m.rcvErr} | Perf% ${fmt(m.rcvPerfPct)}% | Índice ${fmt(m.rcvIndex)}%
" +
            "Def: tent ${m.defAttempts} | digs ${m.defDigs} | err ${m.defErrors} | Digs% ${fmt(m.defDigPct)}%
" +
            "Lev: assist ${m.setAssists} | acertos ${m.setAcertos} | erros ${m.setErros}"
    }
    override fun getItemCount() = items.size
    fun submitData(newItems: List<PlayerMetrics>) { items = newItems; notifyDataSetChanged() }
    private fun fmt(v: Double) = String.format("%.1f", v*100)
}
