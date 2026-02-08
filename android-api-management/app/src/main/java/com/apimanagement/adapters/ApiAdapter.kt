package com.apimanagement.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.models.ApiModel

class ApiAdapter(
    private var apiList: List<ApiModel>,
    private val onItemClick: (ApiModel) -> Unit
) : RecyclerView.Adapter<ApiAdapter.ApiViewHolder>() {

    class ApiViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvApiName: TextView = view.findViewById(R.id.tv_api_name)
        val tvApiEndpoint: TextView = view.findViewById(R.id.tv_api_endpoint)
        val tvApiMethod: TextView = view.findViewById(R.id.tv_api_method)
        val tvApiVersion: TextView = view.findViewById(R.id.tv_api_version)
        val tvApiStatus: TextView = view.findViewById(R.id.tv_api_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ApiViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_api, parent, false)
        return ApiViewHolder(view)
    }

    override fun onBindViewHolder(holder: ApiViewHolder, position: Int) {
        val api = apiList[position]

        holder.tvApiName.text = api.name
        holder.tvApiEndpoint.text = api.endpoint
        holder.tvApiMethod.text = api.method
        holder.tvApiVersion.text = api.version
        holder.tvApiStatus.text = api.status

        // Set status color
        when (api.status) {
            "Active" -> holder.tvApiStatus.setTextColor(Color.parseColor("#4CAF50"))
            "Inactive" -> holder.tvApiStatus.setTextColor(Color.parseColor("#9E9E9E"))
            "Deprecated" -> holder.tvApiStatus.setTextColor(Color.parseColor("#F44336"))
        }

        holder.itemView.setOnClickListener {
            onItemClick(api)
        }
    }

    override fun getItemCount(): Int = apiList.size

    fun updateList(newList: List<ApiModel>) {
        apiList = newList
        notifyDataSetChanged()
    }
}
