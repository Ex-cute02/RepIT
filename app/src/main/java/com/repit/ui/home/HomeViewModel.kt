package com.repit.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repit.core.TimeBank
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

data class SessionInfo(
    val date: String,
    val reps: Int,
    val earnedSeconds: Long
)

class HomeViewModel : ViewModel() {

    val remainingSeconds: StateFlow<Long> = TimeBank.remainingSeconds
    val totalEarnedToday: StateFlow<Long> = TimeBank.totalEarnedToday
    val totalRepsToday: StateFlow<Int> = TimeBank.totalRepsToday
    val dailyCapMinutes: StateFlow<Int> = TimeBank.dailyCapMinutes
    val streakDays: StateFlow<Int> = TimeBank.streakDays

    private val _recentSessions = MutableStateFlow<List<SessionInfo>>(emptyList())
    val recentSessions: StateFlow<List<SessionInfo>> = _recentSessions.asStateFlow()

    private val _isActive = MutableStateFlow(true)
    val isActive: StateFlow<Boolean> = _isActive.asStateFlow()

    init {
        loadRecentSessions()
        // Periodically refresh
        viewModelScope.launch {
            while (isActive) {
                delay(2000)
                loadRecentSessions()
            }
        }
    }

    private fun loadRecentSessions() {
        viewModelScope.launch {
            try {
                val sessions = TimeBank.getRecentSessions(3)
                _recentSessions.value = sessions.map { (date, reps, earned) ->
                    SessionInfo(date, reps, earned)
                }
            } catch (_: Exception) { }
        }
    }
}
