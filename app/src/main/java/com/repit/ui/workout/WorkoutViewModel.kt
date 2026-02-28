package com.repit.ui.workout

import androidx.lifecycle.ViewModel
import com.repit.core.PushUpPhase
import com.repit.core.TimeBank
import com.google.mlkit.vision.pose.Pose
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class WorkoutViewModel : ViewModel() {

    private val _repCount = MutableStateFlow(0)
    val repCount: StateFlow<Int> = _repCount.asStateFlow()

    private val _phase = MutableStateFlow(PushUpPhase.READY)
    val phase: StateFlow<PushUpPhase> = _phase.asStateFlow()

    private val _currentAngle = MutableStateFlow(0f)
    val currentAngle: StateFlow<Float> = _currentAngle.asStateFlow()

    private val _isRunning = MutableStateFlow(false)
    val isRunning: StateFlow<Boolean> = _isRunning.asStateFlow()

    private val _currentPose = MutableStateFlow<Pose?>(null)
    val currentPose: StateFlow<Pose?> = _currentPose.asStateFlow()

    private val _imageWidth = MutableStateFlow(1)
    val imageWidth: StateFlow<Int> = _imageWidth.asStateFlow()

    private val _imageHeight = MutableStateFlow(1)
    val imageHeight: StateFlow<Int> = _imageHeight.asStateFlow()

    private val _useFrontCamera = MutableStateFlow(false)
    val useFrontCamera: StateFlow<Boolean> = _useFrontCamera.asStateFlow()

    private var sessionReps = 0

    val repsPerMinute: StateFlow<Int> = TimeBank.repsPerMinute

    fun onRepCounted(count: Int) {
        _repCount.value = count
        sessionReps = count
    }

    fun onPhaseChanged(phase: PushUpPhase, angle: Float) {
        _phase.value = phase
        _currentAngle.value = angle
    }

    fun onPoseDetected(pose: Pose, width: Int, height: Int) {
        _currentPose.value = pose
        _imageWidth.value = width
        _imageHeight.value = height
    }

    fun toggleRunning() {
        _isRunning.value = !_isRunning.value
        if (!_isRunning.value) {
            // Session ended — save reps to TimeBank
            if (sessionReps > 0) {
                val secondsPerRep = 60L / TimeBank.repsPerMinute.value.coerceAtLeast(1)
                val earnedSeconds = sessionReps * secondsPerRep
                TimeBank.addReps(sessionReps)
                TimeBank.logSession(sessionReps, earnedSeconds)
                TimeBank.updateStreak()
            }
        }
        if (_isRunning.value) {
            sessionReps = 0
            _repCount.value = 0
            _phase.value = PushUpPhase.READY
            _currentAngle.value = 0f
        }
    }

    fun toggleCamera() {
        _useFrontCamera.value = !_useFrontCamera.value
    }

    fun getEarnedPreview(): Pair<Long, Long> {
        val secondsPerRep = 60L / TimeBank.repsPerMinute.value.coerceAtLeast(1)
        val totalSeconds = _repCount.value * secondsPerRep
        return Pair(totalSeconds / 60, totalSeconds % 60)
    }
}
