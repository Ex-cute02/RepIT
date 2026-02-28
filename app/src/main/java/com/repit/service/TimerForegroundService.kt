package com.repit.service

import android.app.Notification
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.repit.MainActivity
import com.repit.RepUnlockApp
import com.repit.core.TimeBank
import com.repit.ui.block.BlockScreenActivity

class TimerForegroundService : Service() {

    private var countDownTimer: CountDownTimer? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START -> startTimer()
            ACTION_STOP -> stopSelf()
        }
        return START_STICKY
    }

    private fun startTimer() {
        val remaining = TimeBank.getRemainingSeconds()
        if (remaining <= 0) {
            stopSelf()
            return
        }

        startForeground(NOTIFICATION_ID, buildNotification(remaining))

        countDownTimer?.cancel()
        countDownTimer = object : CountDownTimer(remaining * 1000L, 1000L) {
            override fun onTick(millisUntilFinished: Long) {
                TimeBank.tick()
                val secs = TimeBank.getRemainingSeconds()
                val notification = buildNotification(secs)
                val nm = getSystemService(NOTIFICATION_SERVICE) as android.app.NotificationManager
                nm.notify(NOTIFICATION_ID, notification)

                if (secs <= 0) {
                    launchBlockScreen()
                    stopSelf()
                }
            }

            override fun onFinish() {
                launchBlockScreen()
                stopSelf()
            }
        }.start()
    }

    private fun launchBlockScreen() {
        val intent = Intent(this, BlockScreenActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        startActivity(intent)
    }

    private fun buildNotification(remainingSeconds: Long): Notification {
        val minutes = remainingSeconds / 60
        val seconds = remainingSeconds % 60
        val timeText = String.format("%d:%02d", minutes, seconds)

        val pendingIntent = PendingIntent.getActivity(
            this, 0,
            Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, RepUnlockApp.TIMER_CHANNEL_ID)
            .setContentTitle("Instagram unlocked")
            .setContentText("$timeText remaining")
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setOngoing(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .setSilent(true)
            .build()
    }

    override fun onDestroy() {
        countDownTimer?.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_START = "com.repit.START_TIMER"
        const val ACTION_STOP = "com.repit.STOP_TIMER"
        private const val NOTIFICATION_ID = 1001

        fun start(context: Context) {
            val intent = Intent(context, TimerForegroundService::class.java).apply {
                action = ACTION_START
            }
            context.startForegroundService(intent)
        }

        fun stop(context: Context) {
            val intent = Intent(context, TimerForegroundService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
        }
    }
}
