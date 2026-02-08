package com.apimanagement.database

import androidx.lifecycle.LiveData
import androidx.room.*
import com.apimanagement.models.ApiModel

@Dao
interface ApiDao {

    @Query("SELECT * FROM apis ORDER BY createdAt DESC")
    fun getAllApis(): LiveData<List<ApiModel>>

    @Query("SELECT * FROM apis WHERE status = :status ORDER BY createdAt DESC")
    fun getApisByStatus(status: String): LiveData<List<ApiModel>>

    @Query("SELECT * FROM apis WHERE id = :id")
    fun getApiById(id: Long): LiveData<ApiModel>

    @Query("SELECT COUNT(*) FROM apis")
    suspend fun getTotalApiCount(): Int

    @Query("SELECT COUNT(*) FROM apis WHERE status = 'Active'")
    suspend fun getActiveApiCount(): Int

    @Query("SELECT SUM(totalCalls) FROM apis")
    suspend fun getTotalCallsCount(): Int

    @Query("SELECT AVG(successRate) FROM apis")
    suspend fun getAverageSuccessRate(): Float

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApi(api: ApiModel): Long

    @Update
    suspend fun updateApi(api: ApiModel)

    @Delete
    suspend fun deleteApi(api: ApiModel)

    @Query("DELETE FROM apis WHERE id = :id")
    suspend fun deleteApiById(id: Long)

    @Query("UPDATE apis SET totalCalls = totalCalls + 1 WHERE id = :id")
    suspend fun incrementApiCalls(id: Long)
}
