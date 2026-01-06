package com.simats.medpredict

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.card.MaterialCardView

class HerbsCarouselAdapter(
    private val herbs: List<Herb>,
    private val onHerbSelected: (Herb, Int) -> Unit
) : RecyclerView.Adapter<HerbsCarouselAdapter.ViewHolder>() {

    private var selectedPosition = 0

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val card: MaterialCardView = view.findViewById(R.id.cardHerb)
        val imgHerb: ImageView = view.findViewById(R.id.imgHerb)
        val tvName: TextView = view.findViewById(R.id.tvHerbName)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_herb_card, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val herb = herbs[position]
        holder.tvName.text = herb.name
        
        // Highlight selected
        if (position == selectedPosition) {
            holder.card.strokeWidth = 3.dpToPx(holder.itemView.context)
            holder.card.strokeColor = holder.itemView.context.getColor(R.color.primary_green)
        } else {
            holder.card.strokeWidth = 0
        }

        Glide.with(holder.itemView.context)
            .load(herb.image)
            .placeholder(R.mipmap.ic_launcher)
            .error(R.mipmap.ic_launcher)
            .centerCrop()
            .into(holder.imgHerb)

        holder.itemView.setOnClickListener {
            val oldPos = selectedPosition
            selectedPosition = position
            notifyItemChanged(oldPos)
            notifyItemChanged(selectedPosition)
            onHerbSelected(herb, position)
        }
    }

    override fun getItemCount() = herbs.size

    private fun Int.dpToPx(context: android.content.Context): Int {
        return (this * context.resources.displayMetrics.density).toInt()
    }
}
