package com.repit.core

import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.accurate.AccuratePoseDetectorOptions

enum class PushUpPhase { READY, DOWN, UP }

/**
 * CameraX ImageAnalysis.Analyzer that uses ML Kit Pose Detection
 * to count push-up reps in real-time.
 */
class PushUpAnalyzer(
    private val onRepCounted: (repCount: Int) -> Unit,
    private val onPhaseChanged: (phase: PushUpPhase, angle: Float) -> Unit,
    private val onPoseDetected: (pose: Pose, imageWidth: Int, imageHeight: Int) -> Unit
) : ImageAnalysis.Analyzer {

    private val detector = PoseDetection.getClient(
        AccuratePoseDetectorOptions.Builder()
            .setDetectorMode(AccuratePoseDetectorOptions.STREAM_MODE)
            .build()
    )

    private var phase = PushUpPhase.READY
    private var repCount = 0
    private var isProcessing = false

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        if (isProcessing) {
            imageProxy.close()
            return
        }
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        isProcessing = true
        val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

        detector.process(image)
            .addOnSuccessListener { pose ->
                onPoseDetected(pose, imageProxy.width, imageProxy.height)
                processPose(pose)
            }
            .addOnFailureListener { e ->
                Log.e("PushUpAnalyzer", "Pose detection failed", e)
            }
            .addOnCompleteListener {
                isProcessing = false
                imageProxy.close()
            }
    }

    private fun processPose(pose: Pose) {
        // Try left side first, then right side
        val angle = getBestElbowAngle(pose)
        if (angle == null) {
            onPhaseChanged(phase, 0f)
            return
        }

        when {
            angle < 90f && phase != PushUpPhase.DOWN -> {
                phase = PushUpPhase.DOWN
                onPhaseChanged(phase, angle)
            }
            angle > 160f && phase == PushUpPhase.DOWN -> {
                phase = PushUpPhase.UP
                repCount++
                onRepCounted(repCount)
                onPhaseChanged(phase, angle)
                // Reset to ready for next rep
                phase = PushUpPhase.READY
            }
            else -> {
                onPhaseChanged(phase, angle)
            }
        }
    }

    private fun getBestElbowAngle(pose: Pose): Float? {
        val leftAngle = getElbowAngle(
            pose,
            PoseLandmark.LEFT_SHOULDER,
            PoseLandmark.LEFT_ELBOW,
            PoseLandmark.LEFT_WRIST
        )
        val rightAngle = getElbowAngle(
            pose,
            PoseLandmark.RIGHT_SHOULDER,
            PoseLandmark.RIGHT_ELBOW,
            PoseLandmark.RIGHT_WRIST
        )

        return when {
            leftAngle != null && rightAngle != null -> minOf(leftAngle, rightAngle)
            leftAngle != null -> leftAngle
            rightAngle != null -> rightAngle
            else -> null
        }
    }

    private fun getElbowAngle(
        pose: Pose,
        shoulderType: Int,
        elbowType: Int,
        wristType: Int
    ): Float? {
        val shoulder = pose.getPoseLandmark(shoulderType) ?: return null
        val elbow = pose.getPoseLandmark(elbowType) ?: return null
        val wrist = pose.getPoseLandmark(wristType) ?: return null

        // Only use if confidence is reasonable
        if (shoulder.inFrameLikelihood < 0.5f ||
            elbow.inFrameLikelihood < 0.5f ||
            wrist.inFrameLikelihood < 0.5f
        ) return null

        return calculateAngle(shoulder, elbow, wrist)
    }

    fun reset() {
        repCount = 0
        phase = PushUpPhase.READY
    }

    fun close() {
        detector.close()
    }
}
