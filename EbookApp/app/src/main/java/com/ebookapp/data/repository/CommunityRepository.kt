package com.ebookapp.data.repository

import com.ebookapp.data.model.CommunityPost
import com.ebookapp.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CommunityRepository @Inject constructor(
    private val firebaseService: FirebaseService
) {
    
    fun getCommunityPosts(): Flow<List<CommunityPost>> = 
        firebaseService.getCommunityPosts()
    
    suspend fun createPost(post: CommunityPost): Result<Unit> = 
        firebaseService.createPost(post)
}
