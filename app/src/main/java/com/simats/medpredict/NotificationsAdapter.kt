package com.simats.medpredict

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Removed local Notification class, now using NotificationItem from RetrofitClient

class NotificationsAdapter(private val notifications: List<NotificationItem>) :
    RecyclerView.Adapter<NotificationsAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.notification_item, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val notification = notifications[position]
        
        // Map types to icons
        val iconRes = when (notification.type) {
            "checkin" -> R.drawable.ic_checkin
            "guidance" -> R.drawable.ic_guidance
            "milestone" -> R.drawable.ic_insights
            "update" -> R.id.nav_profile // Using profile icon for update as per image
            else -> R.drawable.ic_checkin
        }
        
        // Safety check for drawable vs menu id (the image shows ic_profile)
        // Let's use drawable if possible
        val finalIcon = if (notification.type == "update") R.drawable.ic_profile else iconRes

        holder.icon.setImageResource(finalIcon)
        holder.title.text = notification.title
        holder.timestamp.text = notification.timestamp
    }

    override fun getItemCount() = notifications.size

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val icon: ImageView = itemView.findViewById(R.id.ivNotificationIcon)
        val title: TextView = itemView.findViewById(R.id.tvNotificationTitle)
        val timestamp: TextView = itemView.findViewById(R.id.tvNotificationTimestamp)
    }
}
