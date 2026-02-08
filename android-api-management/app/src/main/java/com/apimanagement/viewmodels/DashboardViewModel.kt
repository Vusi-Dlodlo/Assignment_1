package com.apimanagement.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.viewModelScope
import com.apimanagement.database.AppDatabase
import com.apimanagement.models.*
import com.apimanagement.repositories.ApiRepository
import com.apimanagement.repositories.UserRepository
import com.apimanagement.repositories.ConsumerRepository
import kotlinx.coroutines.launch

class DashboardViewModel(application: Application) : AndroidViewModel(application) {

    private val apiRepository: ApiRepository
    private val userRepository: UserRepository
    private val consumerRepository: ConsumerRepository

    private val _dashboardData = MutableLiveData<DashboardData>()
    val dashboardData: LiveData<DashboardData> = _dashboardData

    init {
        val database = AppDatabase.getDatabase(application)
        apiRepository = ApiRepository(database.apiDao())
        userRepository = UserRepository(database.userDao())
        consumerRepository = ConsumerRepository(database.consumerDao())

        loadDashboardData()
    }

    fun loadDashboardData() = viewModelScope.launch {
        val apiStats = apiRepository.getApiStatistics()
        val userStats = userRepository.getUserStatistics()
        val consumerStats = consumerRepository.getConsumerStatistics()

        // Create sample recent activities
        val recentActivities = listOf(
            ActivityLog(1, "API_CREATED", "New API endpoint created", System.currentTimeMillis(), "Admin"),
            ActivityLog(2, "USER_ONBOARDED", "New developer onboarded", System.currentTimeMillis() - 3600000, "Admin"),
            ActivityLog(3, "CONSUMER_ADDED", "New consumer registered", System.currentTimeMillis() - 7200000, "System")
        )

        _dashboardData.postValue(
            DashboardData(apiStats, userStats, consumerStats, recentActivities)
        )
    }

    fun refreshDashboard() {
        loadDashboardData()
    }
}
