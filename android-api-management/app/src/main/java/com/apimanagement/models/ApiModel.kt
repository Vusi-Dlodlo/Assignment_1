package com.apimanagement.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

@Entity(tableName = "apis")
data class ApiModel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val endpoint: String,
    val method: String, // GET, POST, PUT, DELETE
    val description: String,
    val version: String,
    val status: String, // Active, Inactive, Deprecated
    val category: String,
    val baseUrl: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
    val totalCalls: Int = 0,
    val successRate: Float = 0.0f,
    val avgResponseTime: Float = 0.0f,
    val lastCallTime: Long = 0
)

data class ApiStatistics(
    val totalApis: Int,
    val activeApis: Int,
    val totalCalls: Int,
    val avgSuccessRate: Float
)
