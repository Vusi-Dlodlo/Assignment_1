package com.apimanagement.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.apimanagement.database.AppDatabase
import com.apimanagement.models.ConsumerModel
import com.apimanagement.models.ConsumerStatistics
import com.apimanagement.repositories.ConsumerRepository
import kotlinx.coroutines.launch

class ConsumerViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ConsumerRepository
    val allConsumers: LiveData<List<ConsumerModel>>

    init {
        val consumerDao = AppDatabase.getDatabase(application).consumerDao()
        repository = ConsumerRepository(consumerDao)
        allConsumers = repository.allConsumers
    }

    fun getConsumersByStatus(status: String): LiveData<List<ConsumerModel>> {
        return repository.getConsumersByStatus(status)
    }

    fun getConsumersByTier(tier: String): LiveData<List<ConsumerModel>> {
        return repository.getConsumersByTier(tier)
    }

    fun getConsumerById(id: Long): LiveData<ConsumerModel> {
        return repository.getConsumerById(id)
    }

    fun insertConsumer(consumer: ConsumerModel) = viewModelScope.launch {
        repository.insertConsumer(consumer)
    }

    fun updateConsumer(consumer: ConsumerModel) = viewModelScope.launch {
        repository.updateConsumer(consumer)
    }

    fun deleteConsumer(consumer: ConsumerModel) = viewModelScope.launch {
        repository.deleteConsumer(consumer)
    }

    fun deleteConsumerById(id: Long) = viewModelScope.launch {
        repository.deleteConsumerById(id)
    }

    suspend fun getConsumerStatistics(): ConsumerStatistics {
        return repository.getConsumerStatistics()
    }
}
