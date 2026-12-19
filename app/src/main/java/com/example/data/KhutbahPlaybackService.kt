package com.example.data

import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class KhutbahPlayerState(
    val recordingId: String = "",
    val title: String = "",
    val speaker: String = "",
    val isPlaying: Boolean = false,
    val isPreparing: Boolean = false,
    val isOffline: Boolean = false,
    val positionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val errorMessage: String? = null
)

class KhutbahPlaybackService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private var mediaPlayer: MediaPlayer? = null
    private var wakeLock: PowerManager.WakeLock? = null
    private var progressJob: Job? = null
    private var isForegroundStarted = false
    private var isPrepared = false

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopAndCleanup()
                return START_NOT_STICKY
            }
            ACTION_TOGGLE_PAUSE -> {
                togglePause()
                return START_NOT_STICKY
            }
            ACTION_SEEK -> {
                val targetMs = intent.getLongExtra(EXTRA_SEEK_MS, 0L)
                seekTo(targetMs)
                return START_NOT_STICKY
            }
            ACTION_SKIP -> {
                val deltaMs = intent.getLongExtra(EXTRA_SKIP_DELTA_MS, 0L)
                val current = _playerState.value.positionMs
                val duration = _playerState.value.durationMs
                val next = (current + deltaMs).coerceIn(0L, if (duration > 0L) duration else Long.MAX_VALUE)
                seekTo(next)
                return START_NOT_STICKY
            }
            ACTION_SPEED -> {
                val speed = intent.getFloatExtra(EXTRA_SPEED, 1.0f).coerceIn(0.75f, 2.0f)
                setSpeed(speed)
                return START_NOT_STICKY
            }
            ACTION_PLAY -> {
                val id = intent.getStringExtra(EXTRA_ID) ?: return START_NOT_STICKY
                val title = intent.getStringExtra(EXTRA_TITLE) ?: "Khutbah"
                val speaker = intent.getStringExtra(EXTRA_SPEAKER) ?: ""
                val source = intent.getStringExtra(EXTRA_SOURCE) ?: return START_NOT_STICKY
                val isOffline = intent.getBooleanExtra(EXTRA_IS_OFFLINE, false)
                playSource(id, title, speaker, source, isOffline)
            }
        }
        return START_NOT_STICKY
    }

    private fun playSource(
        id: String,
        title: String,
        speaker: String,
        source: String,
        isOffline: Boolean
    ) {
        NotificationHelper.ensureChannels(this)
        acquireWakeLock()
        _playerState.update {
            KhutbahPlayerState(
                recordingId = id,
                title = title,
                speaker = speaker,
                isPlaying = false,
                isPreparing = true,
                isOffline = isOffline,
                positionMs = 0L,
                durationMs = 0L,
                playbackSpeed = it.playbackSpeed,
                errorMessage = null
            )
        }
        val notif = buildNotification(title, speaker, isPlaying = false, isOffline = isOffline, status = "Loading audio...")
        val started = runCatching {
            if (!isForegroundStarted) {
                startForeground(NOTIFICATION_ID, notif)
                isForegroundStarted = true
            } else {
                notifyUpdate(notif)
            }
            true
        }.getOrDefault(false)
        if (!started) {
            _playerState.update { it.copy(isPreparing = false, errorMessage = "Could not start playback service.") }
            releaseWakeLock()
            stopSelf()
            return
        }

        stopPlayerOnly()
        val ok = runCatching {
            val player = MediaPlayer()
            mediaPlayer = player
            isPrepared = false
            player.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                    .build()
            )
            player.setOnPreparedListener { mp ->
                if (mediaPlayer !== mp) return@setOnPreparedListener
                isPrepared = true
                applySpeedToPlayer(mp, _playerState.value.playbackSpeed)
                mp.start()
                val duration = mp.duration.toLong().coerceAtLeast(0L)
                _playerState.update {
                    it.copy(
                        isPreparing = false,
                        isPlaying = true,
                        durationMs = duration,
                        positionMs = 0L,
                        errorMessage = null
                    )
                }
                notifyUpdate(buildNotification(title, speaker, isPlaying = true, isOffline = isOffline))
                startProgressLoop()
            }
            player.setOnCompletionListener {
                _playerState.update {
                    it.copy(isPlaying = false, isPreparing = false, positionMs = it.durationMs)
                }
                stopProgressLoop()
                notifyUpdate(buildNotification(title, speaker, isPlaying = false, isOffline = isOffline, status = "Finished"))
            }
            player.setOnErrorListener { _, _, _ ->
                _playerState.update {
                    it.copy(
                        isPlaying = false,
                        isPreparing = false,
                        errorMessage = "Unable to play this recording. Check connection or audio link."
                    )
                }
                stopProgressLoop()
                notifyUpdate(buildNotification(title, speaker, isPlaying = false, isOffline = isOffline, status = "Playback error"))
                true
            }
            player.setDataSource(source)
            player.prepareAsync()
        }.isSuccess

        if (!ok) {
            _playerState.update {
                it.copy(isPreparing = false, isPlaying = false, errorMessage = "Invalid audio source.")
            }
        }
    }

    private fun togglePause() {
        val player = mediaPlayer ?: return
        if (!isPrepared) return
        val state = _playerState.value
        runCatching {
            if (player.isPlaying) {
                player.pause()
                stopProgressLoop()
                _playerState.update { it.copy(isPlaying = false, positionMs = player.currentPosition.toLong().coerceAtLeast(0L)) }
                notifyUpdate(buildNotification(state.title, state.speaker, isPlaying = false, isOffline = state.isOffline))
            } else {
                applySpeedToPlayer(player, state.playbackSpeed)
                player.start()
                _playerState.update { it.copy(isPlaying = true) }
                startProgressLoop()
                notifyUpdate(buildNotification(state.title, state.speaker, isPlaying = true, isOffline = state.isOffline))
            }
        }
    }

    private fun seekTo(targetMs: Long) {
        val player = mediaPlayer ?: return
        if (!isPrepared) return
        runCatching {
            val safe = targetMs.coerceIn(0L, player.duration.toLong().coerceAtLeast(0L))
            player.seekTo(safe.toInt())
            _playerState.update { it.copy(positionMs = safe) }
        }
    }

    private fun setSpeed(speed: Float) {
        _playerState.update { it.copy(playbackSpeed = speed) }
        val player = mediaPlayer ?: return
        if (isPrepared) {
            applySpeedToPlayer(player, speed)
        }
    }

    private fun applySpeedToPlayer(player: MediaPlayer, speed: Float) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            runCatching {
                val params: PlaybackParams = player.playbackParams
                params.speed = speed
                if (!player.isPlaying) {
                    // Avoid starting playback implicitly on older Android builds when paused
                    val wasPlaying = player.isPlaying
                    player.playbackParams = params
                    if (!wasPlaying) player.pause()
                } else {
                    player.playbackParams = params
                }
            }
        }
    }

    private fun startProgressLoop() {
        stopProgressLoop()
        progressJob = serviceScope.launch {
            while (true) {
                val p = mediaPlayer
                if (p != null && isPrepared) {
                    val pos = runCatching { p.currentPosition.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                    val dur = runCatching { p.duration.toLong().coerceAtLeast(0L) }.getOrDefault(0L)
                    val playing = runCatching { p.isPlaying }.getOrDefault(false)
                    _playerState.update {
                        it.copy(positionMs = pos, durationMs = dur, isPlaying = playing)
                    }
                    if (!playing) break
                } else {
                    break
                }
                delay(500L)
            }
        }
    }

    private fun stopProgressLoop() {
        progressJob?.cancel()
        progressJob = null
    }

    private fun buildNotification(
        title: String,
        speaker: String,
        isPlaying: Boolean,
        isOffline: Boolean,
        status: String? = null
    ) = run {
        val openIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingOpen = PendingIntent.getActivity(
            this, 6100, openIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val toggleIntent = Intent(this, KhutbahPlaybackService::class.java).apply { action = ACTION_TOGGLE_PAUSE }
        val pendingToggle = PendingIntent.getService(
            this, 6101, toggleIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val stopIntent = Intent(this, KhutbahPlaybackService::class.java).apply { action = ACTION_STOP }
        val pendingStop = PendingIntent.getService(
            this, 6102, stopIntent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val subtitle = status ?: buildString {
            if (speaker.isNotBlank()) append(speaker).append(" · ")
            append(if (isOffline) "Offline" else "Streaming")
        }

        NotificationCompat.Builder(this, NotificationHelper.CHANNEL_COMMUNITY)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title.ifBlank { "Khutbah Archive" })
            .setContentText(subtitle)
            .setContentIntent(pendingOpen)
            .setOngoing(isPlaying)
            .setSilent(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .addAction(
                if (isPlaying) android.R.drawable.ic_media_pause else android.R.drawable.ic_media_play,
                if (isPlaying) "Pause" else "Play",
                pendingToggle
            )
            .addAction(android.R.drawable.ic_menu_close_clear_cancel, "Stop", pendingStop)
            .build()
    }

    private fun notifyUpdate(notification: android.app.Notification) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        runCatching { nm?.notify(NOTIFICATION_ID, notification) }
    }

    private fun stopPlayerOnly() {
        stopProgressLoop()
        isPrepared = false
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
                wakeLock = pm.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MasjidUmar::KhutbahWakeLock")
            }
            if (wakeLock?.isHeld == false) {
                wakeLock?.acquire(90 * 60 * 1000L)
            }
        }
    }

    private fun releaseWakeLock() {
        runCatching {
            if (wakeLock?.isHeld == true) wakeLock?.release()
        }
        wakeLock = null
    }

    private fun stopAndCleanup() {
        stopPlayerOnly()
        releaseWakeLock()
        _playerState.value = KhutbahPlayerState()
        if (isForegroundStarted) {
            runCatching { stopForeground(STOP_FOREGROUND_REMOVE) }
            isForegroundStarted = false
        }
        stopSelf()
    }

    override fun onDestroy() {
        stopPlayerOnly()
        releaseWakeLock()
        serviceScope.cancel()
        super.onDestroy()
    }

    companion object {
        const val ACTION_PLAY = "com.example.KHUTBAH_PLAY"
        const val ACTION_TOGGLE_PAUSE = "com.example.KHUTBAH_TOGGLE_PAUSE"
        const val ACTION_SEEK = "com.example.KHUTBAH_SEEK"
        const val ACTION_SKIP = "com.example.KHUTBAH_SKIP"
        const val ACTION_SPEED = "com.example.KHUTBAH_SPEED"
        const val ACTION_STOP = "com.example.KHUTBAH_STOP"

        const val EXTRA_ID = "extra_khutbah_id"
        const val EXTRA_TITLE = "extra_khutbah_title"
        const val EXTRA_SPEAKER = "extra_khutbah_speaker"
        const val EXTRA_SOURCE = "extra_khutbah_source"
        const val EXTRA_IS_OFFLINE = "extra_khutbah_offline"
        const val EXTRA_SEEK_MS = "extra_khutbah_seek_ms"
        const val EXTRA_SKIP_DELTA_MS = "extra_khutbah_skip_ms"
        const val EXTRA_SPEED = "extra_khutbah_speed"

        private const val NOTIFICATION_ID = 6060

        private val _playerState = MutableStateFlow(KhutbahPlayerState())
        val playerState: StateFlow<KhutbahPlayerState> = _playerState.asStateFlow()

        fun playRecording(context: Context, recording: KhutbahRecording) {
            val manager = KhutbahAudioManager(context)
            val (source, isOffline) = manager.getBestPlayableSource(recording)
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply {
                action = ACTION_PLAY
                putExtra(EXTRA_ID, recording.id)
                putExtra(EXTRA_TITLE, recording.title)
                putExtra(EXTRA_SPEAKER, recording.speaker)
                putExtra(EXTRA_SOURCE, source)
                putExtra(EXTRA_IS_OFFLINE, isOffline)
            }
            runCatching { ContextCompat.startForegroundService(context, intent) }
        }

        fun togglePause(context: Context) {
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply { action = ACTION_TOGGLE_PAUSE }
            runCatching { context.startService(intent) }
        }

        fun seekTo(context: Context, positionMs: Long) {
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply {
                action = ACTION_SEEK
                putExtra(EXTRA_SEEK_MS, positionMs)
            }
            runCatching { context.startService(intent) }
        }

        fun skipBy(context: Context, deltaMs: Long) {
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply {
                action = ACTION_SKIP
                putExtra(EXTRA_SKIP_DELTA_MS, deltaMs)
            }
            runCatching { context.startService(intent) }
        }

        fun setSpeed(context: Context, speed: Float) {
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply {
                action = ACTION_SPEED
                putExtra(EXTRA_SPEED, speed)
            }
            runCatching { context.startService(intent) }
        }

        fun stop(context: Context) {
            val intent = Intent(context, KhutbahPlaybackService::class.java).apply { action = ACTION_STOP }
            runCatching { context.startService(intent) }
        }

        fun formatDurationMs(ms: Long): String {
            if (ms <= 0L) return "0:00"
            val totalSec = ms / 1000L
            val h = totalSec / 3600L
            val m = (totalSec % 3600L) / 60L
            val s = totalSec % 60L
            return if (h > 0L) String.format(java.util.Locale.US, "%d:%02d:%02d", h, m, s)
            else String.format(java.util.Locale.US, "%d:%02d", m, s)
        }
    }
}
