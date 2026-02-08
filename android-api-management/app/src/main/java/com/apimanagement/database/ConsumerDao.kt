package com.apimanagement.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.apimanagement.models.ConsumerModel

@Dao
interface ConsumerDao {

    @Query("SELECT * FROM consumers ORDER BY createdAt DESC")
    fun getAllConsumers(): LiveData<List<ConsumerModel>>

    @Query("SELECT * FROM consumers WHERE status = :status ORDER BY createdAt DESC")
    fun getConsumersByStatus(status: String): LiveData<List<ConsumerModel>>

    @Query("SELECT * FROM consumers WHERE subscriptionTier = :tier ORDER BY createdAt DESC")
    fun getConsumersByTier(tier: String): LiveData<List<ConsumerModel>>

    @Query("SELECT * FROM consumers WHERE id = :id")
    fun getConsumerById(id: Long): LiveData<ConsumerModel>

    @Query("SELECT COUNT(*) FROM consumers")
    suspend fun getTotalConsumerCount(): Int

    @Query("SELECT COUNT(*) FROM consumers WHERE status = 'Active'")
    suspend fun getActiveConsumerCount(): Int

    @Query("SELECT SUM(totalRequests) FROM consumers")
    suspend fun getTotalRequestsCount(): Int

    @Query("SELECT COUNT(*) FROM consumers WHERE subscriptionTier IN ('Premium', 'Enterprise')")
    suspend fun getPremiumConsumerCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsumer(consumer: ConsumerModel): Long

    @Update
    suspend fun updateConsumer(consumer: ConsumerModel)

    @Delete
    suspend fun deleteConsumer(consumer: ConsumerModel)

    @Query("DELETE FROM consumers WHERE id = :id")
    suspend fun deleteConsumerById(id: Long)

    @Query("UPDATE consumers SET totalRequests = totalRequests + 1 WHERE id = :id")
    suspend fun incrementConsumerRequests(id: Long)
}
