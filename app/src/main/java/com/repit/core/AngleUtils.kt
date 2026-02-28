package com.repit.core

import android.graphics.PointF
import com.google.mlkit.vision.pose.PoseLandmark
import kotlin.math.abs
import kotlin.math.atan2

/**
 * Calculates the angle (in degrees) formed at point [b] between vectors ba and bc.
 * Uses atan2 for robust angle calculation.
 */
fun calculateAngle(a: PointF, b: PointF, c: PointF): Float {
    val radians = atan2(
        (c.y - b.y).toDouble(),
        (c.x - b.x).toDouble()
    ) - atan2(
        (a.y - b.y).toDouble(),
        (a.x - b.x).toDouble()
    )
    var angle = Math.toDegrees(abs(radians)).toFloat()
    if (angle > 180f) angle = 360f - angle
    return angle
}

/**
 * Overload that accepts PoseLandmark directly for convenience.
 */
fun calculateAngle(a: PoseLandmark, b: PoseLandmark, c: PoseLandmark): Float {
    return calculateAngle(
        PointF(a.position.x, a.position.y),
        PointF(b.position.x, b.position.y),
        PointF(c.position.x, c.position.y)
    )
}
