package com.repit.ui.block

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.repit.MainActivity
import com.repit.core.TimeBank
import com.repit.ui.theme.AccentOrange
import com.repit.ui.theme.AccentRed
import com.repit.ui.theme.Background
import com.repit.ui.theme.Surface
import com.repit.ui.theme.TextMuted
import com.repit.ui.theme.TextPrimary
import com.repit.ui.theme.RepUnlockTheme
import com.repit.ui.theme.bebasNeueFamily

class BlockScreenActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RepUnlockTheme {
                BlockScreen(
                    onEarnTime = {
                        val intent = Intent(this, MainActivity::class.java).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            putExtra("navigate_to", "workout")
                        }
                        startActivity(intent)
                        finish()
                    },
                    onExitInstagram = {
                        moveTaskToBack(true)
                        finish()
                    }
                )
            }
        }
    }
}

@Composable
private fun BlockScreen(
    onEarnTime: () -> Unit,
    onExitInstagram: () -> Unit
) {
    val remaining by TimeBank.remainingSeconds.collectAsState()
    val minutes = remaining / 60
    val seconds = remaining % 60
    val timeText = String.format("%d:%02d", minutes, seconds)

    // Shake animation for lock icon
    val infiniteTransition = rememberInfiniteTransition(label = "shake")
    val shakeOffset by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "shakeOffset"
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        Background,
                        Surface,
                        Background
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        // Blurred background effect
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(20.dp)
                .background(Background.copy(alpha = 0.9f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(40.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated lock icon
            Icon(
                Icons.Default.Lock,
                contentDescription = null,
                tint = AccentRed,
                modifier = Modifier
                    .size(80.dp)
                    .graphicsLayer {
                        translationX = shakeOffset
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // TIME'S UP text
            Text(
                text = "TIME'S UP",
                fontFamily = bebasNeueFamily,
                fontSize = 48.sp,
                letterSpacing = 4.sp,
                color = AccentRed,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Remaining time
            Text(
                text = timeText,
                fontFamily = bebasNeueFamily,
                fontSize = 36.sp,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Do push-ups to earn more Instagram time",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Earn Time button
            Button(
                onClick = onEarnTime,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = AccentOrange),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null, tint = TextPrimary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EARN TIME NOW",
                    fontFamily = bebasNeueFamily,
                    fontSize = 20.sp,
                    letterSpacing = 1.sp,
                    color = TextPrimary
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Exit Instagram button
            OutlinedButton(
                onClick = onExitInstagram,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = TextMuted)
            ) {
                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "EXIT INSTAGRAM",
                    fontFamily = bebasNeueFamily,
                    fontSize = 16.sp,
                    letterSpacing = 1.sp
                )
            }
        }
    }
}
