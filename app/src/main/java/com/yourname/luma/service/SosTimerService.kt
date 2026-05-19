package com.yourname.luma.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.CountDownTimer
import android.os.IBinder
import androidx.core.app.NotificationCompat

class SosTimerService : Service() {

    private var timer: CountDownTimer? = null
    private val CHANNEL_ID = "sos_timer_channel"
    private val NOTIFICATION_ID = 1

    companion object {
        const val ACTION_START_TIMER = "com.yourname.luma.ACTION_START_TIMER"
        const val ACTION_UPDATE_NOTIFICATION = "com.yourname.luma.ACTION_UPDATE_NOTIFICATION"
        const val ACTION_STOP_TIMER = "com.yourname.luma.ACTION_STOP_TIMER"
        const val EXTRA_CONTACT_NAME = "contact_name"
        const val EXTRA_DURATION_MS = "duration_ms"
        
        const val ACTION_TIMER_TICK = "com.yourname.luma.TIMER_TICK"
        const val ACTION_TIMER_FINISHED = "com.yourname.luma.TIMER_FINISHED"
        const val EXTRA_SECONDS_REMAINING = "seconds_remaining"
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_START_TIMER -> {
                val contactName = intent.getStringExtra(EXTRA_CONTACT_NAME) ?: "Contact"
                val duration = intent.getLongExtra(EXTRA_DURATION_MS, 20000L)

                createNotificationChannel()
                val notification = createNotification(contactName)
                startForeground(NOTIFICATION_ID, notification)

                startTimer(duration)
            }
            ACTION_UPDATE_NOTIFICATION -> {
                val contactName = intent.getStringExtra(EXTRA_CONTACT_NAME) ?: "Contact"
                val notificationManager = getSystemService(NotificationManager::class.java)
                notificationManager.notify(NOTIFICATION_ID, createNotification(contactName))
            }
            ACTION_STOP_TIMER -> {
                stopTimer()
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }
        return START_NOT_STICKY
    }

    private fun startTimer(duration: Long) {
        timer?.cancel()
        timer = object : CountDownTimer(duration, 1000) {
            override fun onTick(millisUntilFinished: Long) {
                val secondsRemaining = (millisUntilFinished / 1000).toInt()
                val broadcastIntent = Intent(ACTION_TIMER_TICK).apply {
                    putExtra(EXTRA_SECONDS_REMAINING, secondsRemaining)
                    setPackage(packageName)
                }
                sendBroadcast(broadcastIntent)
            }

            override fun onFinish() {
                val broadcastIntent = Intent(ACTION_TIMER_FINISHED).apply {
                    setPackage(packageName)
                }
                sendBroadcast(broadcastIntent)
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
            }
        }.start()
    }

    private fun stopTimer() {
        timer?.cancel()
        timer = null
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "SOS Timer",
            NotificationManager.IMPORTANCE_LOW
        )
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(channel)
    }

    private fun createNotification(contactName: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Luma SOS Active")
            .setContentText("Calling $contactName")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setOngoing(true)
            .build()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        stopTimer()
        super.onDestroy()
    }
}
