package com.apimanagement.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.models.ConsumerModel

class ConsumerAdapter(
    private var consumerList: List<ConsumerModel>,
    private val onItemClick: (ConsumerModel) -> Unit
) : RecyclerView.Adapter<ConsumerAdapter.ConsumerViewHolder>() {

    class ConsumerViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvConsumerName: TextView = view.findViewById(R.id.tv_consumer_name)
        val tvConsumerCompany: TextView = view.findViewById(R.id.tv_consumer_company)
        val tvConsumerEmail: TextView = view.findViewById(R.id.tv_consumer_email)
        val tvConsumerTier: TextView = view.findViewById(R.id.tv_consumer_tier)
        val tvConsumerStatus: TextView = view.findViewById(R.id.tv_consumer_status)
        val tvConsumerRequests: TextView = view.findViewById(R.id.tv_consumer_requests)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ConsumerViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_consumer, parent, false)
        return ConsumerViewHolder(view)
    }

    override fun onBindViewHolder(holder: ConsumerViewHolder, position: Int) {
        val consumer = consumerList[position]

        holder.tvConsumerName.text = consumer.name
        holder.tvConsumerCompany.text = consumer.companyName
        holder.tvConsumerEmail.text = consumer.email
        holder.tvConsumerTier.text = consumer.subscriptionTier
        holder.tvConsumerStatus.text = consumer.status
        holder.tvConsumerRequests.text = "${consumer.totalRequests} requests"

        // Set tier color
        when (consumer.subscriptionTier) {
            "Free" -> holder.tvConsumerTier.setTextColor(Color.parseColor("#9E9E9E"))
            "Basic" -> holder.tvConsumerTier.setTextColor(Color.parseColor("#2196F3"))
            "Premium" -> holder.tvConsumerTier.setTextColor(Color.parseColor("#FF9800"))
            "Enterprise" -> holder.tvConsumerTier.setTextColor(Color.parseColor("#9C27B0"))
        }

        // Set status color
        when (consumer.status) {
            "Active" -> holder.tvConsumerStatus.setTextColor(Color.parseColor("#4CAF50"))
            "Inactive" -> holder.tvConsumerStatus.setTextColor(Color.parseColor("#9E9E9E"))
            "Suspended" -> holder.tvConsumerStatus.setTextColor(Color.parseColor("#F44336"))
        }

        holder.itemView.setOnClickListener {
            onItemClick(consumer)
        }
    }

    override fun getItemCount(): Int = consumerList.size

    fun updateList(newList: List<ConsumerModel>) {
        consumerList = newList
        notifyDataSetChanged()
    }
}
