package com.apimanagement.adapters

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.apimanagement.R
import com.apimanagement.models.UserModel

class UserAdapter(
    private var userList: List<UserModel>,
    private val onItemClick: (UserModel) -> Unit
) : RecyclerView.Adapter<UserAdapter.UserViewHolder>() {

    class UserViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvUserName: TextView = view.findViewById(R.id.tv_user_name)
        val tvUserEmail: TextView = view.findViewById(R.id.tv_user_email)
        val tvUserRole: TextView = view.findViewById(R.id.tv_user_role)
        val tvUserDepartment: TextView = view.findViewById(R.id.tv_user_department)
        val tvUserStatus: TextView = view.findViewById(R.id.tv_user_status)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): UserViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_user, parent, false)
        return UserViewHolder(view)
    }

    override fun onBindViewHolder(holder: UserViewHolder, position: Int) {
        val user = userList[position]

        holder.tvUserName.text = user.fullName
        holder.tvUserEmail.text = user.email
        holder.tvUserRole.text = user.role
        holder.tvUserDepartment.text = user.department
        holder.tvUserStatus.text = user.status

        // Set status color
        when (user.status) {
            "Active" -> holder.tvUserStatus.setTextColor(Color.parseColor("#4CAF50"))
            "Inactive" -> holder.tvUserStatus.setTextColor(Color.parseColor("#9E9E9E"))
            "Pending" -> holder.tvUserStatus.setTextColor(Color.parseColor("#FFC107"))
        }

        holder.itemView.setOnClickListener {
            onItemClick(user)
        }
    }

    override fun getItemCount(): Int = userList.size

    fun updateList(newList: List<UserModel>) {
        userList = newList
        notifyDataSetChanged()
    }
}
