package com.repit.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "time_bank")

/**
 * Singleton TimeBank backed by DataStore<Preferences>.
 * Manages Instagram time credits earned through push-ups.
 */
object TimeBank {

    private val KEY_REMAINING_SECONDS = longPreferencesKey("remaining_seconds")
    private val KEY_TOTAL_EARNED_TODAY = longPreferencesKey("total_earned_today")
    private val KEY_TOTAL_REPS_TODAY = intPreferencesKey("total_reps_today")
    private val KEY_REPS_PER_MINUTE = intPreferencesKey("reps_per_minute")
    private val KEY_DAILY_CAP_MINUTES = intPreferencesKey("daily_cap_minutes")
    private val KEY_STREAK_DAYS = intPreferencesKey("streak_days")
    private val KEY_LAST_ACTIVE_DATE = stringPreferencesKey("last_active_date")
    private val KEY_TOTAL_REPS_ALL_TIME = intPreferencesKey("total_reps_all_time")
    private val KEY_TOTAL_SESSIONS = intPreferencesKey("total_sessions")
    private val KEY_TOTAL_TIME_EARNED_ALL = longPreferencesKey("total_time_earned_all")
    private val KEY_ONBOARDING_COMPLETE = stringPreferencesKey("onboarding_complete")
    private val KEY_SESSIONS_LOG = stringPreferencesKey("sessions_log")
    private val KEY_BLOCK_ON_CAP = stringPreferencesKey("block_on_cap")
    private val KEY_SHOW_NOTIFICATION = stringPreferencesKey("show_notification")

    private lateinit var dataStore: DataStore<Preferences>
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    private val _remainingSeconds = MutableStateFlow(0L)
    val remainingSeconds: StateFlow<Long> = _remainingSeconds.asStateFlow()

    private val _totalEarnedToday = MutableStateFlow(0L)
    val totalEarnedToday: StateFlow<Long> = _totalEarnedToday.asStateFlow()

    private val _totalRepsToday = MutableStateFlow(0)
    val totalRepsToday: StateFlow<Int> = _totalRepsToday.asStateFlow()

    private val _repsPerMinute = MutableStateFlow(10)
    val repsPerMinute: StateFlow<Int> = _repsPerMinute.asStateFlow()

    private val _dailyCapMinutes = MutableStateFlow(30)
    val dailyCapMinutes: StateFlow<Int> = _dailyCapMinutes.asStateFlow()

    private val _streakDays = MutableStateFlow(0)
    val streakDays: StateFlow<Int> = _streakDays.asStateFlow()

    private val _totalRepsAllTime = MutableStateFlow(0)
    val totalRepsAllTime: StateFlow<Int> = _totalRepsAllTime.asStateFlow()

    private val _totalSessions = MutableStateFlow(0)
    val totalSessions: StateFlow<Int> = _totalSessions.asStateFlow()

    private val _totalTimeEarnedAll = MutableStateFlow(0L)
    val totalTimeEarnedAll: StateFlow<Long> = _totalTimeEarnedAll.asStateFlow()

    private val _onboardingComplete = MutableStateFlow(false)
    val onboardingComplete: StateFlow<Boolean> = _onboardingComplete.asStateFlow()

    private val _blockOnCap = MutableStateFlow(true)
    val blockOnCap: StateFlow<Boolean> = _blockOnCap.asStateFlow()

    private val _showNotification = MutableStateFlow(true)
    val showNotification: StateFlow<Boolean> = _showNotification.asStateFlow()

    fun init(context: Context) {
        dataStore = context.applicationContext.dataStore
        scope.launch {
            dataStore.data.first().let { prefs ->
                _remainingSeconds.value = prefs[KEY_REMAINING_SECONDS] ?: 0L
                _totalEarnedToday.value = prefs[KEY_TOTAL_EARNED_TODAY] ?: 0L
                _totalRepsToday.value = prefs[KEY_TOTAL_REPS_TODAY] ?: 0
                _repsPerMinute.value = prefs[KEY_REPS_PER_MINUTE] ?: 10
                _dailyCapMinutes.value = prefs[KEY_DAILY_CAP_MINUTES] ?: 30
                _streakDays.value = prefs[KEY_STREAK_DAYS] ?: 0
                _totalRepsAllTime.value = prefs[KEY_TOTAL_REPS_ALL_TIME] ?: 0
                _totalSessions.value = prefs[KEY_TOTAL_SESSIONS] ?: 0
                _totalTimeEarnedAll.value = prefs[KEY_TOTAL_TIME_EARNED_ALL] ?: 0L
                _onboardingComplete.value = (prefs[KEY_ONBOARDING_COMPLETE] ?: "false") == "true"
                _blockOnCap.value = (prefs[KEY_BLOCK_ON_CAP] ?: "true") == "true"
                _showNotification.value = (prefs[KEY_SHOW_NOTIFICATION] ?: "true") == "true"
            }
        }
    }

    fun getRemainingSeconds(): Long = _remainingSeconds.value

    /**
     * Add reps and compute earned seconds.
     * Seconds per rep = 60 / repsPerMinute
     */
    fun addReps(count: Int) {
        val secondsPerRep = 60L / _repsPerMinute.value.coerceAtLeast(1)
        val earnedSeconds = count * secondsPerRep
        val capSeconds = _dailyCapMinutes.value * 60L
        val newEarnedToday = (_totalEarnedToday.value + earnedSeconds).coerceAtMost(capSeconds)
        val actualEarned = newEarnedToday - _totalEarnedToday.value
        val newRemaining = _remainingSeconds.value + actualEarned

        _remainingSeconds.value = newRemaining
        _totalEarnedToday.value = newEarnedToday
        _totalRepsToday.value += count
        _totalRepsAllTime.value += count
        _totalTimeEarnedAll.value += actualEarned

        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_REMAINING_SECONDS] = newRemaining
                prefs[KEY_TOTAL_EARNED_TODAY] = newEarnedToday
                prefs[KEY_TOTAL_REPS_TODAY] = _totalRepsToday.value
                prefs[KEY_TOTAL_REPS_ALL_TIME] = _totalRepsAllTime.value
                prefs[KEY_TOTAL_TIME_EARNED_ALL] = _totalTimeEarnedAll.value
            }
        }
    }

    /** Called every second by ForegroundService countdown */
    fun tick() {
        val newVal = (_remainingSeconds.value - 1).coerceAtLeast(0)
        _remainingSeconds.value = newVal
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_REMAINING_SECONDS] = newVal
            }
        }
    }

    /** Log a completed workout session */
    fun logSession(reps: Int, earnedSeconds: Long) {
        _totalSessions.value += 1
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_TOTAL_SESSIONS] = _totalSessions.value
                val existingJson = prefs[KEY_SESSIONS_LOG] ?: "[]"
                val arr = try { JSONArray(existingJson) } catch (_: Exception) { JSONArray() }
                val session = JSONObject().apply {
                    put("date", SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date()))
                    put("reps", reps)
                    put("earned", earnedSeconds)
                }
                arr.put(session)
                // Keep last 50 sessions
                while (arr.length() > 50) arr.remove(0)
                prefs[KEY_SESSIONS_LOG] = arr.toString()
            }
        }
    }

    /** Get recent sessions as list of Triple(date, reps, earned) */
    fun getRecentSessions(count: Int = 3): List<Triple<String, Int, Long>> {
        return runBlocking {
            val prefs = dataStore.data.first()
            val json = prefs[KEY_SESSIONS_LOG] ?: "[]"
            val arr = try { JSONArray(json) } catch (_: Exception) { JSONArray() }
            val list = mutableListOf<Triple<String, Int, Long>>()
            for (i in (arr.length() - 1) downTo maxOf(0, arr.length() - count)) {
                val obj = arr.getJSONObject(i)
                list.add(Triple(obj.getString("date"), obj.getInt("reps"), obj.getLong("earned")))
            }
            list
        }
    }

    fun getSessionsFlow(): Flow<List<Triple<String, Int, Long>>> {
        return dataStore.data.map { prefs ->
            val json = prefs[KEY_SESSIONS_LOG] ?: "[]"
            val arr = try { JSONArray(json) } catch (_: Exception) { JSONArray() }
            val list = mutableListOf<Triple<String, Int, Long>>()
            for (i in 0 until arr.length()) {
                val obj = arr.getJSONObject(i)
                list.add(Triple(obj.getString("date"), obj.getInt("reps"), obj.getLong("earned")))
            }
            list
        }
    }

    /** Update streak, called on daily reset or app launch */
    fun updateStreak() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        scope.launch {
            dataStore.edit { prefs ->
                val lastDate = prefs[KEY_LAST_ACTIVE_DATE] ?: ""
                if (lastDate != today && _totalRepsToday.value > 0) {
                    prefs[KEY_STREAK_DAYS] = (_streakDays.value + 1)
                    _streakDays.value += 1
                }
                prefs[KEY_LAST_ACTIVE_DATE] = today
            }
        }
    }

    fun setRepsPerMinute(value: Int) {
        _repsPerMinute.value = value
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_REPS_PER_MINUTE] = value
            }
        }
    }

    fun setDailyCapMinutes(value: Int) {
        _dailyCapMinutes.value = value
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_DAILY_CAP_MINUTES] = value
            }
        }
    }

    fun setOnboardingComplete(complete: Boolean) {
        _onboardingComplete.value = complete
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_ONBOARDING_COMPLETE] = if (complete) "true" else "false"
            }
        }
    }

    fun setBlockOnCap(enabled: Boolean) {
        _blockOnCap.value = enabled
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_BLOCK_ON_CAP] = if (enabled) "true" else "false"
            }
        }
    }

    fun setShowNotification(enabled: Boolean) {
        _showNotification.value = enabled
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_SHOW_NOTIFICATION] = if (enabled) "true" else "false"
            }
        }
    }

    /** Daily reset — called by WorkManager at midnight */
    fun dailyReset() {
        updateStreak()
        _remainingSeconds.value = 0
        _totalEarnedToday.value = 0
        _totalRepsToday.value = 0
        scope.launch {
            dataStore.edit { prefs ->
                prefs[KEY_REMAINING_SECONDS] = 0L
                prefs[KEY_TOTAL_EARNED_TODAY] = 0L
                prefs[KEY_TOTAL_REPS_TODAY] = 0
            }
        }
    }
}
