package com.apimanagement.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserModel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val email: String,
    val fullName: String,
    val role: String, // Admin, Developer, Viewer
    val department: String,
    val status: String, // Active, Inactive, Pending
    val phoneNumber: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val lastLoginAt: Long = 0,
    val apiAccessCount: Int = 0,
    val profileImageUrl: String = ""
)

data class UserStatistics(
    val totalUsers: Int,
    val activeUsers: Int,
    val pendingUsers: Int,
    val adminCount: Int,
    val developerCount: Int
)
