package com.repit.ui.workout

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.repit.core.PushUpPhase
import com.repit.ui.theme.AccentOrange
import com.repit.ui.theme.AccentRed
import com.repit.ui.theme.Background
import com.repit.ui.theme.Border
import com.repit.ui.theme.SuccessGreen
import com.repit.ui.theme.Surface
import com.repit.ui.theme.SurfaceVariant
import com.repit.ui.theme.TextMuted
import com.repit.ui.theme.TextPrimary
import com.repit.ui.theme.bebasNeueFamily
import nl.dionsegijn.konfetti.compose.KonfettiView
import nl.dionsegijn.konfetti.core.Party
import nl.dionsegijn.konfetti.core.Position
import nl.dionsegijn.konfetti.core.emitter.Emitter
import java.util.concurrent.TimeUnit

@Composable
fun WorkoutScreen(
    viewModel: WorkoutViewModel = viewModel()
) {
    val repCount by viewModel.repCount.collectAsState()
    val phase by viewModel.phase.collectAsState()
    val currentAngle by viewModel.currentAngle.collectAsState()
    val isRunning by viewModel.isRunning.collectAsState()
    val pose by viewModel.currentPose.collectAsState()
    val imageWidth by viewModel.imageWidth.collectAsState()
    val imageHeight by viewModel.imageHeight.collectAsState()
    val useFrontCamera by viewModel.useFrontCamera.collectAsState()

    val haptic = LocalHapticFeedback.current
    var lastRepCount by remember { mutableStateOf(0) }
    var showConfetti by remember { mutableStateOf(false) }

    // Haptic on each new rep
    LaunchedEffect(repCount) {
        if (repCount > lastRepCount && repCount > 0) {
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (repCount % 10 == 0) {
                showConfetti = true
            }
            lastRepCount = repCount
        }
    }

    val (earnedMin, earnedSec) = viewModel.getEarnedPreview()

    Box(modifier = Modifier.fillMaxSize()) {
        // Camera preview (full screen)
        CameraPreview(
            modifier = Modifier.fillMaxSize(),
            useFrontCamera = useFrontCamera,
            isRunning = isRunning,
            onRepCounted = viewModel::onRepCounted,
            onPhaseChanged = viewModel::onPhaseChanged,
            onPoseDetected = viewModel::onPoseDetected
        )

        // Skeleton overlay
        if (isRunning && pose != null) {
            SkeletonOverlay(
                modifier = Modifier.fillMaxSize(),
                pose = pose,
                imageWidth = imageWidth,
                imageHeight = imageHeight,
                isMirrored = useFrontCamera
            )
        }

        // Confetti
        if (showConfetti) {
            KonfettiView(
                modifier = Modifier.fillMaxSize(),
                parties = listOf(
                    Party(
                        emitter = Emitter(duration = 2, TimeUnit.SECONDS).perSecond(50),
                        position = Position.Relative(0.5, 0.0),
                        colors = listOf(0xFFFF2D55.toInt(), 0xFFFF6B35.toInt(), 0xFF00E676.toInt())
                    )
                )
            )
            LaunchedEffect(showConfetti) {
                kotlinx.coroutines.delay(3000)
                showConfetti = false
            }
        }

        // Top bar with camera toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Phase badge
            val phaseColor by animateColorAsState(
                when (phase) {
                    PushUpPhase.READY -> TextMuted
                    PushUpPhase.DOWN -> AccentRed
                    PushUpPhase.UP -> SuccessGreen
                },
                label = "phaseColor"
            )

            AnimatedContent(
                targetState = phase,
                transitionSpec = {
                    (slideInVertically { -it } + fadeIn()) togetherWith
                            (slideOutVertically { it } + fadeOut())
                },
                label = "phaseBadge"
            ) { currentPhase ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(phaseColor.copy(alpha = 0.2f))
                        .border(1.dp, phaseColor.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = currentPhase.name,
                        fontFamily = bebasNeueFamily,
                        fontSize = 18.sp,
                        color = phaseColor,
                        letterSpacing = 2.sp
                    )
                }
            }

            // Camera switch
            IconButton(
                onClick = { viewModel.toggleCamera() },
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Surface.copy(alpha = 0.7f))
                    .size(48.dp)
            ) {
                Icon(
                    Icons.Default.Cameraswitch,
                    contentDescription = "Switch camera",
                    tint = TextPrimary
                )
            }
        }

        // Bottom panel
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(0.dp),
            colors = CardDefaults.cardColors(containerColor = Surface.copy(alpha = 0.95f)),
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Drag indicator
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Border)
                )

                Spacer(modifier = Modifier.height(20.dp))

                // Giant rep counter with spring animation
                val animatedRepScale by animateFloatAsState(
                    targetValue = if (repCount != lastRepCount - 1) 1f else 1.2f,
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessLow
                    ),
                    label = "repScale"
                )

                AnimatedContent(
                    targetState = repCount,
                    transitionSpec = {
                        (scaleIn(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            )
                        ) + fadeIn()) togetherWith (scaleOut() + fadeOut())
                    },
                    label = "repCounter"
                ) { count ->
                    Text(
                        text = "$count",
                        fontFamily = bebasNeueFamily,
                        fontSize = 80.sp,
                        color = AccentOrange,
                        textAlign = TextAlign.Center,
                        letterSpacing = 2.sp
                    )
                }

                Text(
                    text = "PUSH-UPS",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextMuted,
                    letterSpacing = 3.sp
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Angle gauge + earn preview row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Elbow angle gauge
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AngleGauge(
                            angle = currentAngle,
                            modifier = Modifier.size(60.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${currentAngle.toInt()}°",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }

                    // Earn preview
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.FitnessCenter,
                                contentDescription = null,
                                tint = AccentOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Will earn",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Text(
                            text = "${earnedMin}m ${earnedSec}s",
                            fontFamily = bebasNeueFamily,
                            fontSize = 24.sp,
                            color = SuccessGreen
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Start / Stop button
                Button(
                    onClick = { viewModel.toggleRunning() },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRunning) AccentRed else AccentOrange
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        if (isRunning) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isRunning) "STOP WORKOUT" else "START WORKOUT",
                        fontFamily = bebasNeueFamily,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp,
                        color = TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(80.dp)) // Bottom nav clearance
            }
        }
    }
}

@Composable
private fun AngleGauge(
    angle: Float,
    modifier: Modifier = Modifier
) {
    val animatedAngle by animateFloatAsState(
        targetValue = angle,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "angleGauge"
    )

    Canvas(modifier = modifier) {
        val strokeWidth = 6.dp.toPx()
        val padding = strokeWidth / 2
        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
        val topLeft = Offset(padding, padding)

        // Background arc
        drawArc(
            color = SurfaceVariant,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )

        // Value arc
        val sweep = (animatedAngle / 180f) * 180f
        val arcColor = when {
            animatedAngle < 90f -> AccentRed
            animatedAngle < 160f -> AccentOrange
            else -> SuccessGreen
        }
        drawArc(
            color = arcColor,
            startAngle = 180f,
            sweepAngle = sweep,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
        )
    }
}
