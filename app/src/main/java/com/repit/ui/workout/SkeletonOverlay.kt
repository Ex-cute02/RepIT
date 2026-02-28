package com.repit.ui.workout

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseLandmark
import com.repit.ui.theme.AccentOrange
import com.repit.ui.theme.AccentRed
import com.repit.ui.theme.SuccessGreen
import com.repit.ui.theme.TextPrimary

// Keypoint connections for drawing the skeleton
private val BODY_CONNECTIONS = listOf(
    // Face
    PoseLandmark.LEFT_EAR to PoseLandmark.LEFT_EYE,
    PoseLandmark.LEFT_EYE to PoseLandmark.NOSE,
    PoseLandmark.NOSE to PoseLandmark.RIGHT_EYE,
    PoseLandmark.RIGHT_EYE to PoseLandmark.RIGHT_EAR,
    // Upper body
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.RIGHT_SHOULDER,
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_ELBOW,
    PoseLandmark.LEFT_ELBOW to PoseLandmark.LEFT_WRIST,
    PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_ELBOW,
    PoseLandmark.RIGHT_ELBOW to PoseLandmark.RIGHT_WRIST,
    // Torso
    PoseLandmark.LEFT_SHOULDER to PoseLandmark.LEFT_HIP,
    PoseLandmark.RIGHT_SHOULDER to PoseLandmark.RIGHT_HIP,
    PoseLandmark.LEFT_HIP to PoseLandmark.RIGHT_HIP,
    // Lower body
    PoseLandmark.LEFT_HIP to PoseLandmark.LEFT_KNEE,
    PoseLandmark.LEFT_KNEE to PoseLandmark.LEFT_ANKLE,
    PoseLandmark.RIGHT_HIP to PoseLandmark.RIGHT_KNEE,
    PoseLandmark.RIGHT_KNEE to PoseLandmark.RIGHT_ANKLE,
)

// Highlighted joints (active during push-ups)
private val ACTIVE_JOINTS = setOf(
    PoseLandmark.LEFT_SHOULDER,
    PoseLandmark.RIGHT_SHOULDER,
    PoseLandmark.LEFT_ELBOW,
    PoseLandmark.RIGHT_ELBOW,
    PoseLandmark.LEFT_WRIST,
    PoseLandmark.RIGHT_WRIST,
)

@Composable
fun SkeletonOverlay(
    modifier: Modifier = Modifier,
    pose: Pose?,
    imageWidth: Int,
    imageHeight: Int,
    isMirrored: Boolean = false
) {
    Canvas(modifier = modifier) {
        if (pose == null) return@Canvas

        val scaleX = size.width / imageWidth.toFloat()
        val scaleY = size.height / imageHeight.toFloat()

        fun translateX(x: Float): Float {
            return if (isMirrored) size.width - (x * scaleX) else x * scaleX
        }

        fun translateY(y: Float): Float {
            return y * scaleY
        }

        fun getOffset(landmark: PoseLandmark?): Offset? {
            if (landmark == null || landmark.inFrameLikelihood < 0.3f) return null
            return Offset(translateX(landmark.position.x), translateY(landmark.position.y))
        }

        // Draw connections
        BODY_CONNECTIONS.forEach { (startType, endType) ->
            val startLandmark = pose.getPoseLandmark(startType)
            val endLandmark = pose.getPoseLandmark(endType)
            val startOffset = getOffset(startLandmark)
            val endOffset = getOffset(endLandmark)

            if (startOffset != null && endOffset != null) {
                val isActive = startType in ACTIVE_JOINTS || endType in ACTIVE_JOINTS
                val lineColor = if (isActive) AccentOrange else TextPrimary.copy(alpha = 0.6f)
                drawLine(
                    color = lineColor,
                    start = startOffset,
                    end = endOffset,
                    strokeWidth = 4f,
                    cap = StrokeCap.Round
                )
            }
        }

        // Draw keypoints
        val allLandmarks = listOf(
            PoseLandmark.LEFT_SHOULDER, PoseLandmark.RIGHT_SHOULDER,
            PoseLandmark.LEFT_ELBOW, PoseLandmark.RIGHT_ELBOW,
            PoseLandmark.LEFT_WRIST, PoseLandmark.RIGHT_WRIST,
            PoseLandmark.LEFT_HIP, PoseLandmark.RIGHT_HIP,
            PoseLandmark.LEFT_KNEE, PoseLandmark.RIGHT_KNEE,
            PoseLandmark.LEFT_ANKLE, PoseLandmark.RIGHT_ANKLE,
            PoseLandmark.NOSE
        )

        allLandmarks.forEach { type ->
            val landmark = pose.getPoseLandmark(type)
            val offset = getOffset(landmark)
            if (offset != null) {
                val isActive = type in ACTIVE_JOINTS
                val dotColor = when {
                    isActive -> AccentOrange
                    else -> SuccessGreen
                }
                val radius = if (isActive) 10f else 7f

                // Glow effect for active joints
                if (isActive) {
                    drawCircle(
                        color = dotColor.copy(alpha = 0.3f),
                        radius = radius * 2,
                        center = offset
                    )
                }
                drawCircle(
                    color = dotColor,
                    radius = radius,
                    center = offset
                )
            }
        }
    }
}
