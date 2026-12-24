package com.example.media

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadata
import android.media.session.MediaController
import android.media.session.MediaSessionManager
import android.media.session.PlaybackState
import android.service.notification.NotificationListenerService
import androidx.core.app.NotificationManagerCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class NowPlayingSnapshot(
    val hasAccess: Boolean = false,
    val isActive: Boolean = false,
    val isPlaying: Boolean = false,
    val title: String = "",
    val artist: String = "",
    val albumArt: Bitmap? = null,
    val packageName: String = ""
)

/**
 * Strictly used to obtain active MediaSession controllers via MediaSessionManager.
 * Does NOT read or store notification content.
 */
class NowPlayingListenerService : NotificationListenerService() {
    override fun onListenerConnected() {
        super.onListenerConnected()
        NowPlayingHub.refresh(this)
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        NowPlayingHub.clear()
    }
}

object NowPlayingHub {
    private val _snapshot = MutableStateFlow(NowPlayingSnapshot())
    val snapshot: StateFlow<NowPlayingSnapshot> = _snapshot.asStateFlow()

    fun hasNotificationAccess(context: Context): Boolean {
        return try {
            NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName)
        } catch (_: Exception) {
            false
        }
    }

    fun current(context: Context): NowPlayingSnapshot {
        refresh(context)
        return _snapshot.value
    }

    fun refresh(context: Context) {
        if (!hasNotificationAccess(context)) {
            _snapshot.value = NowPlayingSnapshot(hasAccess = false)
            return
        }
        try {
            val mgr = context.getSystemService(Context.MEDIA_SESSION_SERVICE) as? MediaSessionManager
            val component = ComponentName(context, NowPlayingListenerService::class.java)
            val controllers = mgr?.getActiveSessions(component).orEmpty()
            val chosen = pickController(controllers)
            if (chosen == null) {
                _snapshot.value = NowPlayingSnapshot(hasAccess = true, isActive = false)
                return
            }
            val meta = chosen.metadata
            val playback = chosen.playbackState
            val title = meta?.getString(MediaMetadata.METADATA_KEY_TITLE).orEmpty().trim()
            val artist = meta?.getString(MediaMetadata.METADATA_KEY_ARTIST)
                ?: meta?.getString(MediaMetadata.METADATA_KEY_ALBUM_ARTIST).orEmpty().trim()
            val art = meta?.getBitmap(MediaMetadata.METADATA_KEY_ALBUM_ART)
                ?: meta?.getBitmap(MediaMetadata.METADATA_KEY_ART)
            val playing = playback?.state == PlaybackState.STATE_PLAYING

            _snapshot.value = NowPlayingSnapshot(
                hasAccess = true,
                isActive = title.isNotEmpty() || artist.isNotEmpty() || art != null,
                isPlaying = playing,
                title = title.ifBlank { "Untitled track" },
                artist = artist,
                albumArt = art,
                packageName = chosen.packageName.orEmpty()
            )
        } catch (_: SecurityException) {
            _snapshot.value = NowPlayingSnapshot(hasAccess = false)
        } catch (_: Exception) {
            _snapshot.value = NowPlayingSnapshot(hasAccess = true, isActive = false)
        }
    }

    fun clear() {
        _snapshot.value = NowPlayingSnapshot(hasAccess = false)
    }

    private fun pickController(list: List<MediaController>): MediaController? {
        if (list.isEmpty()) return null
        return list.firstOrNull { it.playbackState?.state == PlaybackState.STATE_PLAYING }
            ?: list.firstOrNull { it.metadata != null }
            ?: list.first()
    }
}
