package com.repit.ui.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.repit.core.TimeBank
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DailyStats(
    val dayLabel: String,
    val reps: Int
)

class StatsViewModel : ViewModel() {

    val totalRepsAllTime: StateFlow<Int> = TimeBank.totalRepsAllTime
    val totalSessions: StateFlow<Int> = TimeBank.totalSessions
    val totalTimeEarnedAll: StateFlow<Long> = TimeBank.totalTimeEarnedAll
    val streakDays: StateFlow<Int> = TimeBank.streakDays

    private val _weeklyData = MutableStateFlow<List<DailyStats>>(emptyList())
    val weeklyData: StateFlow<List<DailyStats>> = _weeklyData.asStateFlow()

    private val _allSessions = MutableStateFlow<List<Triple<String, Int, Long>>>(emptyList())
    val allSessions: StateFlow<List<Triple<String, Int, Long>>> = _allSessions.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            TimeBank.getSessionsFlow().collect { sessions ->
                _allSessions.value = sessions.reversed()

                // Calculate weekly data
                val cal = Calendar.getInstance()
                val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
                val dayFormat = SimpleDateFormat("EEE", Locale.US)
                val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

                val weekly = mutableListOf<DailyStats>()
                for (i in 6 downTo 0) {
                    val dayCal = Calendar.getInstance().apply {
                        add(Calendar.DAY_OF_YEAR, -i)
                    }
                    val dateStr = dateFormat.format(dayCal.time)
                    val dayLabel = dayFormat.format(dayCal.time)
                    val dayReps = sessions
                        .filter { it.first.startsWith(dateStr) }
                        .sumOf { it.second }
                    weekly.add(DailyStats(dayLabel, dayReps))
                }
                _weeklyData.value = weekly
            }
        }
    }
}
