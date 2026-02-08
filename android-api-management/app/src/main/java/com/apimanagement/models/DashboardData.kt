package com.apimanagement.models

data class DashboardData(
    val apiStats: ApiStatistics,
    val userStats: UserStatistics,
    val consumerStats: ConsumerStatistics,
    val recentActivities: List<ActivityLog>
)

data class ActivityLog(
    val id: Long = 0,
    val activityType: String, // API_CREATED, USER_ONBOARDED, CONSUMER_ADDED, etc.
    val description: String,
    val timestamp: Long = System.currentTimeMillis(),
    val performedBy: String
)
