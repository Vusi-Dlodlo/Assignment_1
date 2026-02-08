package com.apimanagement.repositories

import androidx.lifecycle.LiveData
import com.apimanagement.database.ConsumerDao
import com.apimanagement.models.ConsumerModel
import com.apimanagement.models.ConsumerStatistics

class ConsumerRepository(private val consumerDao: ConsumerDao) {

    val allConsumers: LiveData<List<ConsumerModel>> = consumerDao.getAllConsumers()

    fun getConsumersByStatus(status: String): LiveData<List<ConsumerModel>> {
        return consumerDao.getConsumersByStatus(status)
    }

    fun getConsumersByTier(tier: String): LiveData<List<ConsumerModel>> {
        return consumerDao.getConsumersByTier(tier)
    }

    fun getConsumerById(id: Long): LiveData<ConsumerModel> {
        return consumerDao.getConsumerById(id)
    }

    suspend fun getConsumerStatistics(): ConsumerStatistics {
        val total = consumerDao.getTotalConsumerCount()
        val active = consumerDao.getActiveConsumerCount()
        val totalReqs = consumerDao.getTotalRequestsCount() ?: 0
        val premium = consumerDao.getPremiumConsumerCount()

        return ConsumerStatistics(
            totalConsumers = total,
            activeConsumers = active,
            totalRequests = totalReqs,
            premiumConsumers = premium
        )
    }

    suspend fun insertConsumer(consumer: ConsumerModel): Long {
        return consumerDao.insertConsumer(consumer)
    }

    suspend fun updateConsumer(consumer: ConsumerModel) {
        consumerDao.updateConsumer(consumer)
    }

    suspend fun deleteConsumer(consumer: ConsumerModel) {
        consumerDao.deleteConsumer(consumer)
    }

    suspend fun deleteConsumerById(id: Long) {
        consumerDao.deleteConsumerById(id)
    }

    suspend fun incrementConsumerRequests(id: Long) {
        consumerDao.incrementConsumerRequests(id)
    }
}
