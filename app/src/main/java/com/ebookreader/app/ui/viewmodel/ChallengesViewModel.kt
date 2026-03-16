package com.ebookreader.app.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ebookreader.app.data.model.Challenge
import com.ebookreader.app.data.repository.ChallengeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class ChallengesViewModel @Inject constructor(
    private val challengeRepository: ChallengeRepository
) : ViewModel() {

    val activeChallenges: StateFlow<List<Challenge>> = challengeRepository.getActiveChallenges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val completedChallenges: StateFlow<List<Challenge>> = challengeRepository.getCompletedChallenges()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
}
