package com.simats.medpredict

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

class HerbalAdapter(private val herbs: List<Herb>) :
    RecyclerView.Adapter<HerbalAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val imgHerb: ImageView = view.findViewById(R.id.imgHerb)
        val tvName: TextView = view.findViewById(R.id.tvHerbName)
        val tvDesc: TextView = view.findViewById(R.id.tvHerbDesc)
        val tvMatchReason: TextView = view.findViewById(R.id.tvMatchReason)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_herb, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val herb = herbs[position]
        holder.tvName.text = herb.name
        holder.tvDesc.text = herb.description ?: ""
        
        if (!herb.match_reason.isNullOrEmpty()) {
            holder.tvMatchReason.visibility = View.VISIBLE
            holder.tvMatchReason.text = "AI Match: ${herb.match_reason}"
        } else {
            holder.tvMatchReason.visibility = View.GONE
        }

        // Load image using Glide
        if (!herb.image.isNullOrEmpty()) {
            Glide.with(holder.itemView.context)
                .load(herb.image)
                .placeholder(R.mipmap.ic_launcher) // Add a placeholder
                .error(R.mipmap.ic_launcher) // Add error placeholder
                .centerCrop()
                .into(holder.imgHerb)
        }
    }

    override fun getItemCount() = herbs.size
}
