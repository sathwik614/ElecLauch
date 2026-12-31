package com.example.data

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioManager
import android.os.Build
import android.provider.Settings
import kotlin.math.roundToInt

class VolumeController(private val context: Context) {

    private val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    fun readState(
        activeLabel: String = "Media",
        activeIcon: String = "media",
    ): VolumeState {
        val am = audioManager ?: return VolumeState()
        return VolumeState(
            media = readFraction(am, AudioManager.STREAM_MUSIC),
            ring = readFraction(am, AudioManager.STREAM_RING),
            notification = readFraction(am, AudioManager.STREAM_NOTIFICATION),
            alarm = readFraction(am, AudioManager.STREAM_ALARM),
            mediaMuted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                am.isStreamMute(AudioManager.STREAM_MUSIC)
            } else {
                am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
            },
            activeStreamLabel = activeLabel,
            activeStreamIcon = activeIcon,
        )
    }

    fun setStreamFraction(streamType: Int, fraction: Float): VolumeState {
        val am = audioManager ?: return VolumeState()
        val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
        val target = (fraction.coerceIn(0f, 1f) * max).roundToInt().coerceIn(0, max)
        runCatching {
            am.setStreamVolume(streamType, target, 0)
        }
        val (label, icon) = streamMeta(streamType)
        return readState(activeLabel = label, activeIcon = icon)
    }

    fun adjustStream(streamType: Int, direction: Int): VolumeState {
        val am = audioManager ?: return VolumeState()
        runCatching {
            am.adjustStreamVolume(streamType, direction, 0)
        }
        val (label, icon) = streamMeta(streamType)
        return readState(activeLabel = label, activeIcon = icon)
    }

    fun toggleMediaMute(): VolumeState {
        val am = audioManager ?: return VolumeState()
        val isMuted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.isStreamMute(AudioManager.STREAM_MUSIC)
        } else {
            am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0
        }
        runCatching {
            if (isMuted) {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_UNMUTE, 0)
                if (am.getStreamVolume(AudioManager.STREAM_MUSIC) == 0) {
                    val max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC).coerceAtLeast(1)
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, (max * 0.4f).roundToInt().coerceAtLeast(1), 0)
                }
            } else {
                am.adjustStreamVolume(AudioManager.STREAM_MUSIC, AudioManager.ADJUST_MUTE, 0)
            }
        }
        return readState(activeLabel = "Media", activeIcon = "media")
    }

    private fun readFraction(am: AudioManager, stream: Int): Float {
        val max = am.getStreamMaxVolume(stream).coerceAtLeast(1)
        return (am.getStreamVolume(stream).toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    private fun streamMeta(stream: Int): Pair<String, String> = when (stream) {
        AudioManager.STREAM_RING -> "Ring" to "ring"
        AudioManager.STREAM_NOTIFICATION -> "Alerts" to "notification"
        AudioManager.STREAM_ALARM -> "Alarm" to "alarm"
        else -> "Media" to "media"
    }
}

object DefaultLauncherHelper {

    fun isDefaultHome(context: Context): Boolean {
        val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_HOME)
        val info = context.packageManager.resolveActivity(intent, PackageManager.MATCH_DEFAULT_ONLY)
        return info?.activityInfo?.packageName == context.packageName
    }

    fun createRoleRequestIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = context.getSystemService(RoleManager::class.java)
            if (roleManager != null &&
                roleManager.isRoleAvailable(RoleManager.ROLE_HOME) &&
                !roleManager.isRoleHeld(RoleManager.ROLE_HOME)
            ) {
                return roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            }
        }
        return null
    }

    fun openHomeSettings(context: Context) {
        val intent = Intent(Settings.ACTION_HOME_SETTINGS).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching { context.startActivity(intent) }
    }
}
