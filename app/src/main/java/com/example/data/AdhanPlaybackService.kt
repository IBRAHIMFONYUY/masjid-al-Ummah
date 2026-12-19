package com.example.data

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

class AdhanPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var isForegroundStarted = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACTION_STOP_ADHAN) {
            stopAndCleanup()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "Prayer"
        val prayerTime = intent?.getStringExtra(EXTRA_PRAYER_TIME) ?: ""
        val isPreview = intent?.getBooleanExtra(EXTRA_IS_PREVIEW, false) ?: false

        NotificationHelper.ensureChannels(this)
        acquireWakeLock()
        val fgStarted = runCatching {
            startForeground(
                NOTIFICATION_ID,
                buildAdhanNotification(
                    prayerName = prayerName,
                    prayerTime = prayerTime,
                    statusText = if (isPreview) "Playing Adhan preview..." else "Calling Adhan · Tap Stop to silence"
                )
            )
            true
        }.getOrDefault(false)
        isForegroundStarted = fgStarted
        if (!fgStarted) {
            releaseWakeLock()
            stopSelf()
            return START_NOT_STICKY
        }

        stopPlayer()
        val manager = AdhanAudioManager(applicationContext)
        serviceScope.launch {
            if (!isPreview && !manager.isAdhanAudioEnabled()) {
                stopAndCleanup()
                return@launch
            }
            val reciter = manager.getSelectedReciter()
            val isFajr = prayerName.contains("Fajr", ignoreCase = true)
            val (source, isLocal) = manager.getBestPlayableSource(reciter, isFajr)

            val played = runCatching {
                val player = MediaPlayer()
                mediaPlayer = player
                player.setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_ALARM)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                player.setOnPreparedListener { mp ->
                    if (mediaPlayer === mp) {
                        mp.start()
                        val modeLabel = if (isLocal) "Offline · ${reciter.displayName}" else "Streaming · ${reciter.displayName}"
                        val notif = buildAdhanNotification(prayerName, prayerTime, modeLabel)
                        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
                        runCatching { nm?.notify(NOTIFICATION_ID, notif) }
                    }
                }
                player.setOnCompletionListener {
                    stopAndCleanup()
                }
                player.setOnErrorListener { _, _, _ ->
                    fallbackToSystemTone(manager, prayerName, prayerTime)
                    true
                }
                player.setDataSource(source)
                player.prepareAsync()
            }.isSuccess

            if (!played) {
                fallbackToSystemTone(manager, prayerName, prayerTime)
            }
        }

        return START_NOT_STICKY
    }

    private fun fallbackToSystemTone(manager: AdhanAudioManager, prayerName: String, prayerTime: String) {
        stopPlayer()
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? android.app.NotificationManager
        runCatching {
            nm?.notify(
                NOTIFICATION_ID,
                buildAdhanNotification(
                    prayerName = prayerName,
                    prayerTime = prayerTime,
                    statusText = "Download Adhan in Manage for offline voice call"
                )
            )
        }
        mediaPlayer = manager.playSystemAlarmFallback {
            stopAndCleanup()
        }
        if (mediaPlayer == null) {
            stopAndCleanup()
        }
    }

    private fun buildAdhanNotification(
        prayerName: String,
        prayerTime: String,
        statusText: String
    ) = run {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this,
            5100,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, AdhanPlaybackService::class.java).apply {
            action = ACTION_STOP_ADHAN
        }
        val pendingStop = PendingIntent.getService(
            this,
            5101,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = if (prayerTime.isNotBlank()) {
            "Adhan · $prayerName ($prayerTime)"
        } else {
            "Adhan · $prayerName"
        }

        NotificationCompat.Builder(this, NotificationHelper.CHANNEL_PRAYERS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(statusText)
            .setContentIntent(pendingOpen)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(android.R.drawable.ic_media_pause, "Stop Adhan", pendingStop)
            .build()
    }

    private fun stopPlayer() {
        val p = mediaPlayer
        mediaPlayer = null
        if (p != null) {
            runCatching { p.stop() }
            runCatching { p.reset() }
            runCatching { p.release() }
        }
    }

    private fun acquireWakeLock() {
        runCatching {
            if (wakeLock == null) {
                val pm = getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return@runCatching
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MasjidUmar::AdhanWakeLock")
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(5 * 60 * 1000L)
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) {
                wakeLock?.release()
            }
        }
        wakeLock = null
    }

    private fun stopAndCleanup() {
        stopPlayer()
        releaseWakeLock()
        if (isForegroundStarted) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForegroundStarted = false
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopPlayer()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY_ADHAN = "com.example.ACTION_PLAY_ADHAN"
        const val ACTION_STOP_ADHAN = "com.example.ACTION_STOP_ADHAN"
        const val EXTRA_PRAYER_NAME = "extra_adhan_prayer_name"
        const val EXTRA_PRAYER_TIME = "extra_adhan_prayer_time"
        const val EXTRA_IS_PREVIEW = "extra_adhan_is_preview"
        private const val NOTIFICATION_ID = 5050

        fun startAdhan(
            context: Context,
            prayerName: String,
            prayerTime: String = "",
            isPreview: Boolean = false
        ) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_PLAY_ADHAN
                putExtra(EXTRA_PRAYER_NAME, prayerName)
                putExtra(EXTRA_PRAYER_TIME, prayerTime)
                putExtra(EXTRA_IS_PREVIEW, isPreview)
            }
            runCatching {
                ContextCompat.startForegroundService(context, intent)
            }
        }

        fun stopAdhan(context: Context) {
            val intent = Intent(context, AdhanPlaybackService::class.java).apply {
                action = ACTION_STOP_ADHAN
            }
            runCatching { context.startService(intent) }
        }
    }
}
