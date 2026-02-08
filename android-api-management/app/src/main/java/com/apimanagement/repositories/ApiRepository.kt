package com.apimanagement.repositories

import androidx.lifecycle.LiveData
import com.apimanagement.database.ApiDao
import com.apimanagement.models.ApiModel
import com.apimanagement.models.ApiStatistics

class ApiRepository(private val apiDao: ApiDao) {

    val allApis: LiveData<List<ApiModel>> = apiDao.getAllApis()

    fun getApisByStatus(status: String): LiveData<List<ApiModel>> {
        return apiDao.getApisByStatus(status)
    }

    fun getApiById(id: Long): LiveData<ApiModel> {
        return apiDao.getApiById(id)
    }

    suspend fun getApiStatistics(): ApiStatistics {
        val total = apiDao.getTotalApiCount()
        val active = apiDao.getActiveApiCount()
        val totalCalls = apiDao.getTotalCallsCount() ?: 0
        val avgSuccess = apiDao.getAverageSuccessRate() ?: 0.0f

        return ApiStatistics(
            totalApis = total,
            activeApis = active,
            totalCalls = totalCalls,
            avgSuccessRate = avgSuccess
        )
    }

    suspend fun insertApi(api: ApiModel): Long {
        return apiDao.insertApi(api)
    }

    suspend fun updateApi(api: ApiModel) {
        apiDao.updateApi(api)
    }

    suspend fun deleteApi(api: ApiModel) {
        apiDao.deleteApi(api)
    }

    suspend fun deleteApiById(id: Long) {
        apiDao.deleteApiById(id)
    }

    suspend fun incrementApiCalls(id: Long) {
        apiDao.incrementApiCalls(id)
    }
}
