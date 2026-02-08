package com.apimanagement.adapters

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.models.ActivityLog
import java.text.SimpleDateFormat
import java.util.*

class ActivityAdapter(
    private var activityList: List<ActivityLog>
) : RecyclerView.Adapter<ActivityAdapter.ActivityViewHolder>() {

    class ActivityViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvActivityDescription: TextView = view.findViewById(R.id.tv_activity_description)
        val tvActivityTime: TextView = view.findViewById(R.id.tv_activity_time)
        val tvActivityType: TextView = view.findViewById(R.id.tv_activity_type)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActivityViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_activity, parent, false)
        return ActivityViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActivityViewHolder, position: Int) {
        val activity = activityList[position]

        holder.tvActivityDescription.text = activity.description
        holder.tvActivityTime.text = getTimeAgo(activity.timestamp)

        // Extract type from activity type
        val type = when {
            activity.activityType.contains("API") -> "API"
            activity.activityType.contains("USER") -> "USER"
            activity.activityType.contains("CONSUMER") -> "CONSUMER"
            else -> "SYSTEM"
        }
        holder.tvActivityType.text = type
    }

    override fun getItemCount(): Int = activityList.size

    fun updateList(newList: List<ActivityLog>) {
        activityList = newList
        notifyDataSetChanged()
    }

    private fun getTimeAgo(timestamp: Long): String {
        val diff = System.currentTimeMillis() - timestamp
        val seconds = diff / 1000
        val minutes = seconds / 60
        val hours = minutes / 60
        val days = hours / 24

        return when {
            days > 0 -> "$days day${if (days > 1) "s" else ""} ago"
            hours > 0 -> "$hours hour${if (hours > 1) "s" else ""} ago"
            minutes > 0 -> "$minutes minute${if (minutes > 1) "s" else ""} ago"
            else -> "Just now"
        }
    }
}
