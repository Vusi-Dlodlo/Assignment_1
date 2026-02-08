package com.apimanagement.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.apimanagement.database.AppDatabase
import com.apimanagement.models.ApiModel
import com.apimanagement.models.ApiStatistics
import com.apimanagement.repositories.ApiRepository
import kotlinx.coroutines.launch

class ApiViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ApiRepository
    val allApis: LiveData<List<ApiModel>>

    init {
        val apiDao = AppDatabase.getDatabase(application).apiDao()
        repository = ApiRepository(apiDao)
        allApis = repository.allApis
    }

    fun getApisByStatus(status: String): LiveData<List<ApiModel>> {
        return repository.getApisByStatus(status)
    }

    fun getApiById(id: Long): LiveData<ApiModel> {
        return repository.getApiById(id)
    }

    fun insertApi(api: ApiModel) = viewModelScope.launch {
        repository.insertApi(api)
    }

    fun updateApi(api: ApiModel) = viewModelScope.launch {
        repository.updateApi(api)
    }

    fun deleteApi(api: ApiModel) = viewModelScope.launch {
        repository.deleteApi(api)
    }

    fun deleteApiById(id: Long) = viewModelScope.launch {
        repository.deleteApiById(id)
    }

    suspend fun getApiStatistics(): ApiStatistics {
        return repository.getApiStatistics()
    }
}
