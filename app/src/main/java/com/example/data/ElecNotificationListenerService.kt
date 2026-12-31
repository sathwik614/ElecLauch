package com.example.data

import android.app.Notification
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.os.Build
import android.os.SystemClock
import android.provider.Settings
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.compose.runtime.Immutable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@Immutable
data class LockNotificationItem(
    val key: String,
    val packageName: String,
    val appName: String,
    val title: String,
    val text: String,
    val timestampMs: Long,
    val appIcon: Bitmap? = null,
    val contentIntent: PendingIntent? = null,
)

@Immutable
data class ActiveMediaState(
    val packageName: String,
    val appName: String,
    val title: String,
    val artist: String,
    val albumArt: Bitmap? = null,
    val isPlaying: Boolean = false,
    val durationMs: Long = 0L,
    val positionMs: Long = 0L,
    val positionUpdateElapsedMs: Long = 0L,
) {
    fun currentPositionMs(): Long {
        if (!isPlaying || positionUpdateElapsedMs <= 0L) return positionMs.coerceIn(0L, durationMs.coerceAtLeast(1L))
        val delta = (SystemClock.elapsedRealtime() - positionUpdateElapsedMs).coerceAtLeast(0L)
        val raw = positionMs + delta
        return if (durationMs > 0L) raw.coerceIn(0L, durationMs) else raw
    }
}

/**
 * Singleton reactive bridge connecting real Android NotificationListenerService & MediaSessionManager
 * events to the Compose Lock Screen (zero polling bloat, zero fake data).
 */
object ElecSystemBridge {
    private val _notifications = MutableStateFlow<List<LockNotificationItem>>(emptyList())
    val notifications: StateFlow<List<LockNotificationItem>> = _notifications.asStateFlow()

    private val _mediaState = MutableStateFlow<ActiveMediaState?>(null)
    val mediaState: StateFlow<ActiveMediaState?> = _mediaState.asStateFlow()

    private val _listenerConnected = MutableStateFlow(false)
    val listenerConnected: StateFlow<Boolean> = _listenerConnected.asStateFlow()

    @Volatile
    private var serviceInstance: ElecNotificationListenerService? = null

    @Volatile
    private var activeController: MediaController? = null

    fun attachService(service: ElecNotificationListenerService) {
        serviceInstance = service
        _listenerConnected.value = true
    }

    fun detachService() {
        serviceInstance = null
        activeController = null
        _listenerConnected.value = false
    }

    fun updateNotifications(list: List<LockNotificationItem>) {
        _notifications.value = list
    }

    fun updateMedia(controller: MediaController?, state: ActiveMediaState?) {
        activeController = controller
        _mediaState.value = state
    }

    fun togglePlayPause() {
        val ctrl = activeController ?: return
        val pb = ctrl.playbackState?.state
        runCatching {
            if (pb == PlaybackState.STATE_PLAYING) {
                ctrl.transportControls.pause()
            } else {
                ctrl.transportControls.play()
            }
        }
    }

    fun skipNext() {
        runCatching { activeController?.transportControls?.skipToNext() }
    }

    fun skipPrevious() {
        runCatching { activeController?.transportControls?.skipToPrevious() }
    }

    fun seekTo(positionMs: Long) {
        runCatching { activeController?.transportControls?.seekTo(positionMs.coerceAtLeast(0L)) }
    }

    fun openMediaApp(context: Context) {
        val pkg = activeController?.packageName ?: _mediaState.value?.packageName ?: return
        runCatching {
            val intent = context.packageManager.getLaunchIntentForPackage(pkg)?.apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            if (intent != null) context.startActivity(intent)
        }
    }

    fun dismissNotification(key: String) {
        runCatching { serviceInstance?.cancelNotification(key) }
    }

    fun openNotification(item: LockNotificationItem) {
        runCatching { item.contentIntent?.send() }
    }

    fun hasNotificationAccess(context: Context): Boolean {
        val flat = Settings.Secure.getString(
            context.contentResolver,
            "enabled_notification_listeners",
        ) ?: return false
        return flat.contains(context.packageName)
    }

    fun openNotificationAccessSettings(context: Context) {
        runCatching {
            val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }
}

class ElecNotificationListenerService : NotificationListenerService() {

    private var mediaSessionManager: MediaSessionManager? = null
    private var trackedController: MediaController? = null
    private val iconCache = mutableMapOf<String, Bitmap?>()

    private val sessionsListener = MediaSessionManager.OnActiveSessionsChangedListener { controllers ->
        bindBestController(controllers)
    }

    private val controllerCallback = object : MediaController.Callback() {
        override fun onPlaybackStateChanged(state: PlaybackState?) {
            publishMedia(trackedController)
        }

        override fun onMetadataChanged(metadata: MediaMetadata?) {
            publishMedia(trackedController)
        }

        override fun onSessionDestroyed() {
            trackedController = null
            ElecSystemBridge.updateMedia(null, null)
            refreshSessions()
        }
    }

    override fun onListenerConnected() {
        super.onListenerConnected()
        ElecSystemBridge.attachService(this)
        refreshNotifications()
        startMediaMonitoring()
    }

    override fun onListenerDisconnected() {
        stopMediaMonitoring()
        ElecSystemBridge.detachService()
        super.onListenerDisconnected()
    }

    override fun onDestroy() {
        stopMediaMonitoring()
        ElecSystemBridge.detachService()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        refreshNotifications()
        refreshSessions()
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        refreshNotifications()
        refreshSessions()
    }

    private fun startMediaMonitoring() {
        runCatching {
            val mgr = getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager ?: return
            mediaSessionManager = mgr
            val cn = ComponentName(this, ElecNotificationListenerService::class.java)
            mgr.addOnActiveSessionsChangedListener(sessionsListener, cn)
            bindBestController(mgr.getActiveSessions(cn))
        }
    }

    private fun stopMediaMonitoring() {
        runCatching {
            trackedController?.unregisterCallback(controllerCallback)
            trackedController = null
            mediaSessionManager?.removeOnActiveSessionsChangedListener(sessionsListener)
        }
    }

    private fun refreshSessions() {
        runCatching {
            val mgr = mediaSessionManager ?: return
            val cn = ComponentName(this, ElecNotificationListenerService::class.java)
            bindBestController(mgr.getActiveSessions(cn))
        }
    }

    private fun bindBestController(controllers: List<MediaController>?) {
        val list = controllers.orEmpty()
        val chosen = list.firstOrNull {
            it.playbackState?.state == PlaybackState.STATE_PLAYING
        } ?: list.firstOrNull {
            val st = it.playbackState?.state
            st == PlaybackState.STATE_PAUSED || st == PlaybackState.STATE_BUFFERING
        }

        if (chosen?.sessionToken != trackedController?.sessionToken) {
            runCatching { trackedController?.unregisterCallback(controllerCallback) }
            trackedController = chosen
            runCatching { chosen?.registerCallback(controllerCallback) }
        }
        publishMedia(trackedController)
    }

    private fun publishMedia(controller: MediaController?) {
        if (controller == null) {
            ElecSystemBridge.updateMedia(null, null)
            return
        }
        val meta = controller.metadata
        val pb = controller.playbackState
        val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_DISPLAY_TITLE)
            ?: ""
        if (title.isBlank()) {
            ElecSystemBridge.updateMedia(null, null)
            return
        }
        val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST)
            ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM)
            ?: resolveAppLabel(controller.packageName)
        val rawArt = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_DISPLAY_ICON)
        val duration = meta?.getLong(MediaMetadata.METADATA_KEY_DURATION)?.coerceAtLeast(0L) ?: 0L
        val isPlaying = pb?.state == PlaybackState.STATE_PLAYING || pb?.state == PlaybackState.STATE_BUFFERING
        val state = ActiveMediaState(
            packageName = controller.packageName,
            appName = resolveAppLabel(controller.packageName),
            title = title,
            artist = artist,
            albumArt = rawArt,
            isPlaying = isPlaying,
            durationMs = duration,
            positionMs = (pb?.position ?: 0L).coerceAtLeast(0L),
            positionUpdateElapsedMs = pb?.lastPositionUpdateTime ?: SystemClock.elapsedRealtime(),
        )
        ElecSystemBridge.updateMedia(controller, state)
    }

    private fun refreshNotifications() {
        val list = runCatching { activeNotifications }.getOrNull().orEmpty()
        val parsed = list
            .asSequence()
            .filter { sbn ->
                sbn.packageName != packageName &&
                    !sbn.isOngoing &&
                    sbn.notification.category != Notification.CATEGORY_TRANSPORT &&
                    sbn.notification.extras.get(Notification.EXTRA_MEDIA_SESSION) == null
            }
            .mapNotNull { sbn ->
                val extras = sbn.notification.extras
                val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString()?.trim().orEmpty()
                val text = (extras.getCharSequence(Notification.EXTRA_BIG_TEXT)
                    ?: extras.getCharSequence(Notification.EXTRA_TEXT))
                    ?.toString()?.trim().orEmpty()
                if (title.isBlank() && text.isBlank()) return@mapNotNull null
                LockNotificationItem(
                    key = sbn.key,
                    packageName = sbn.packageName,
                    appName = resolveAppLabel(sbn.packageName),
                    title = if (title.isNotBlank()) title else resolveAppLabel(sbn.packageName),
                    text = text,
                    timestampMs = sbn.postTime,
                    appIcon = resolveAppIcon(sbn.packageName),
                    contentIntent = sbn.notification.contentIntent,
                )
            }
            .sortedByDescending { it.timestampMs }
            .take(6)
            .toList()
        ElecSystemBridge.updateNotifications(parsed)
    }

    private fun resolveAppLabel(pkg: String): String = runCatching {
        val pm = packageManager
        val ai = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            pm.getApplicationInfo(pkg, PackageManager.ApplicationInfoFlags.of(0))
        } else {
            @Suppress("DEPRECATION")
            pm.getApplicationInfo(pkg, 0)
        }
        pm.getApplicationLabel(ai).toString()
    }.getOrDefault(pkg.substringAfterLast('.'))

    private fun resolveAppIcon(pkg: String): Bitmap? {
        if (iconCache.containsKey(pkg)) return iconCache[pkg]
        val bmp = runCatching {
            val drawable = packageManager.getApplicationIcon(pkg)
            drawableToSmallBitmap(drawable, 72)
        }.getOrNull()
        iconCache[pkg] = bmp
        return bmp
    }

    private fun drawableToSmallBitmap(drawable: Drawable, sizePx: Int): Bitmap {
        if (drawable is BitmapDrawable && drawable.bitmap != null) {
            return Bitmap.createScaledBitmap(drawable.bitmap, sizePx, sizePx, true)
        }
        val bitmap = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        drawable.setBounds(0, 0, sizePx, sizePx)
        drawable.draw(canvas)
        return bitmap
    }
}
