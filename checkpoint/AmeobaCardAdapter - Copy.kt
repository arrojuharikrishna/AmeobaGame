package com.example.amoeba

import android.graphics.*
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import kotlin.math.min

class AmoebaCardAdapter(
    private var items: List<PlayerCard>,
    private var playerColor: Int,
    private val onClaim: (String) -> Unit
) : RecyclerView.Adapter<AmoebaCardAdapter.CardVH>() {

    fun update(newItems: List<PlayerCard>, newColor: Int) {
        items = newItems
        playerColor = newColor
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CardVH {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_amoeba_card, parent, false)
        return CardVH(view)
    }

    override fun onBindViewHolder(holder: CardVH, position: Int) {
        val item = items[position]
        holder.name.text = item.id
        holder.preview.points = item.points
        holder.preview.lineColor = playerColor
        holder.preview.invalidate()
        holder.claim.isEnabled = !item.claimed
        holder.claim.setOnClickListener {
            Log.d("CLAIM_UI", "Claim button tapped for ${item.id}")
            onClaim(item.id)
        }
    }

    override fun getItemCount() = items.size

    class CardVH(view: View) : RecyclerView.ViewHolder(view) {
        val name: TextView = view.findViewById(R.id.tvCardName)
        val preview: ShapePreviewView = view.findViewById(R.id.shapePreview)
        val claim: Button = view.findViewById(R.id.btnClaim)
    }
}

