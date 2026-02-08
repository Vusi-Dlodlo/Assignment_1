package com.apimanagement.models

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "consumers")
data class ConsumerModel(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val companyName: String,
    val email: String,
    val apiKey: String,
    val status: String, // Active, Suspended, Inactive
    val subscriptionTier: String, // Free, Basic, Premium, Enterprise
    val rateLimit: Int, // requests per minute
    val totalRequests: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val expiryDate: Long = 0,
    val contactPerson: String = "",
    val phoneNumber: String = "",
    val address: String = ""
)

data class ConsumerStatistics(
    val totalConsumers: Int,
    val activeConsumers: Int,
    val totalRequests: Int,
    val premiumConsumers: Int
)
