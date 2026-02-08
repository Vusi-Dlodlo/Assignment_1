package com.apimanagement.viewmodels

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.viewModelScope
import com.apimanagement.database.AppDatabase
import com.apimanagement.models.UserModel
import com.apimanagement.models.UserStatistics
import com.apimanagement.repositories.UserRepository
import kotlinx.coroutines.launch

class UserViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UserRepository
    val allUsers: LiveData<List<UserModel>>

    init {
        val userDao = AppDatabase.getDatabase(application).userDao()
        repository = UserRepository(userDao)
        allUsers = repository.allUsers
    }

    fun getUsersByStatus(status: String): LiveData<List<UserModel>> {
        return repository.getUsersByStatus(status)
    }

    fun getUsersByRole(role: String): LiveData<List<UserModel>> {
        return repository.getUsersByRole(role)
    }

    fun getUserById(id: Long): LiveData<UserModel> {
        return repository.getUserById(id)
    }

    fun insertUser(user: UserModel) = viewModelScope.launch {
        repository.insertUser(user)
    }

    fun updateUser(user: UserModel) = viewModelScope.launch {
        repository.updateUser(user)
    }

    fun deleteUser(user: UserModel) = viewModelScope.launch {
        repository.deleteUser(user)
    }

    fun deleteUserById(id: Long) = viewModelScope.launch {
        repository.deleteUserById(id)
    }

    suspend fun getUserStatistics(): UserStatistics {
        return repository.getUserStatistics()
    }
}
