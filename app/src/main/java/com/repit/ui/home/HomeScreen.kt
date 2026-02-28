package com.repit.ui.home

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseInOutCubic
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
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
import com.repit.ui.theme.dmSansFamily

@Composable
fun HomeScreen(
    onNavigateToWorkout: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val remaining by viewModel.remainingSeconds.collectAsState()
    val earnedToday by viewModel.totalEarnedToday.collectAsState()
    val repsToday by viewModel.totalRepsToday.collectAsState()
    val dailyCap by viewModel.dailyCapMinutes.collectAsState()
    val streak by viewModel.streakDays.collectAsState()
    val recentSessions by viewModel.recentSessions.collectAsState()
    val isActive by viewModel.isActive.collectAsState()
    val context = LocalContext.current

    val hasTime = remaining > 0
    val capSeconds = dailyCap * 60L
    val usedSeconds = earnedToday - remaining
    val progress = if (capSeconds > 0) (earnedToday.toFloat() / capSeconds).coerceIn(0f, 1f) else 0f
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(1000, easing = EaseInOutCubic),
        label = "progressAnim"
    )

    val minutes = remaining / 60
    val seconds = remaining % 60
    val timeText = String.format("%d:%02d", minutes, seconds)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Background)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REPIT",
                style = MaterialTheme.typography.headlineLarge,
                fontFamily = bebasNeueFamily,
                letterSpacing = 3.sp,
                color = TextPrimary
            )

            // Status pill
            val statusColor by animateColorAsState(
                if (isActive) SuccessGreen else AccentRed,
                label = "statusColor"
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(statusColor.copy(alpha = 0.15f))
                    .border(1.dp, statusColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = if (isActive) "ACTIVE" else "INACTIVE",
                    style = MaterialTheme.typography.labelSmall,
                    color = statusColor,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Hero card with time ring
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Surface),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Glowing ring
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(200.dp)
                ) {
                    Canvas(modifier = Modifier.size(200.dp)) {
                        val strokeWidth = 12.dp.toPx()
                        val radius = (size.minDimension - strokeWidth) / 2
                        val topLeft = Offset(
                            (size.width - radius * 2) / 2,
                            (size.height - radius * 2) / 2
                        )

                        // Background ring
                        drawArc(
                            color = SurfaceVariant,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )

                        // Progress ring
                        val ringColor = if (hasTime) SuccessGreen else AccentRed
                        drawArc(
                            brush = Brush.sweepGradient(
                                listOf(ringColor, ringColor.copy(alpha = 0.4f))
                            ),
                            startAngle = -90f,
                            sweepAngle = animatedProgress * 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = Size(radius * 2, radius * 2),
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                        )
                    }

                    // Time display
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        AnimatedContent(
                            targetState = timeText,
                            transitionSpec = {
                                (slideInVertically { -it / 2 } + fadeIn()) togetherWith
                                        (slideOutVertically { it / 2 } + fadeOut())
                            },
                            label = "timeAnim"
                        ) { time ->
                            Text(
                                text = time,
                                fontFamily = bebasNeueFamily,
                                fontSize = 56.sp,
                                letterSpacing = 2.sp,
                                color = if (hasTime) SuccessGreen else AccentRed,
                                textAlign = TextAlign.Center
                            )
                        }
                        Text(
                            text = "REMAINING",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextMuted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                // Open Instagram button
                val btnColor by animateColorAsState(
                    if (hasTime) SuccessGreen else AccentRed,
                    label = "btnColor"
                )
                Button(
                    onClick = {
                        try {
                            val intent = context.packageManager
                                .getLaunchIntentForPackage("com.instagram.android")
                            if (intent != null) {
                                context.startActivity(intent)
                            } else {
                                val webIntent = Intent(
                                    Intent.ACTION_VIEW,
                                    Uri.parse("https://www.instagram.com")
                                )
                                context.startActivity(webIntent)
                            }
                        } catch (_: Exception) { }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = btnColor),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        if (hasTime) Icons.Default.PlayArrow else Icons.Default.Lock,
                        contentDescription = null,
                        tint = if (hasTime) Color.Black else TextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (hasTime) "OPEN INSTAGRAM" else "LOCKED",
                        fontFamily = bebasNeueFamily,
                        fontSize = 20.sp,
                        letterSpacing = 1.sp,
                        color = if (hasTime) Color.Black else TextPrimary
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Earn More Time button
                OutlinedButton(
                    onClick = onNavigateToWorkout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentOrange),
                    border = ButtonDefaults.outlinedButtonBorder.copy(
                        brush = Brush.linearGradient(listOf(AccentOrange, AccentOrange.copy(alpha = 0.5f)))
                    )
                ) {
                    Icon(Icons.Default.FitnessCenter, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "EARN MORE TIME",
                        fontFamily = bebasNeueFamily,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Stats row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(
                modifier = Modifier.weight(1f),
                label = "PUSH-UPS",
                value = "$repsToday",
                color = AccentOrange
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "EARNED",
                value = "${earnedToday / 60}m",
                color = SuccessGreen
            )
            StatCard(
                modifier = Modifier.weight(1f),
                label = "STREAK",
                value = "${streak}d",
                color = AccentRed,
                icon = true
            )
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Recent Activity
        if (recentSessions.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Surface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "RECENT ACTIVITY",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextMuted,
                        letterSpacing = 2.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    recentSessions.forEach { session ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "${session.reps} push-ups",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = session.date,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextMuted
                                )
                            }
                            Text(
                                text = "+${session.earnedSeconds / 60}m ${session.earnedSeconds % 60}s",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(80.dp)) // Bottom nav clearance
    }
}

@Composable
private fun StatCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    color: Color,
    icon: Boolean = false
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = Surface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon) {
                Icon(
                    Icons.Default.LocalFireDepartment,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = value,
                fontFamily = bebasNeueFamily,
                fontSize = 28.sp,
                color = color,
                textAlign = TextAlign.Center
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                textAlign = TextAlign.Center
            )
        }
    }
}
