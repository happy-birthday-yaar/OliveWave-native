package com.olivewave.app.data.playlist

import com.olivewave.app.data.generate.youtubeVideoIdOrNull
import com.olivewave.app.data.ytmusic.YtMusicAuthManager
import com.olivewave.app.playback.PlayableTrack
import com.olivewave.app.playback.toGeneratedTrack
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.StateFlow

/**
 * Coordinates the local heart state with optional YouTube Music account likes:
 * the liked-songs playlist is the single source, and account sync follows the
 * desired state set through this controller.
 */
@Singleton
class TrackLikeController @Inject constructor(
    private val likedSongsManager: LikedSongsManager,
    private val ytAuth: YtMusicAuthManager,
) {
    val youTubeConnection = ytAuth.connection

    val likedTrackKeys: StateFlow<Set<String>> = likedSongsManager.likedTrackKeys

    fun isLiked(track: PlayableTrack, likedKeys: Set<String> = likedTrackKeys.value): Boolean =
        track.toGeneratedTrack().isLikedIn(likedKeys)

    /** Flips the heart. Returns the new state; throws when storage could not be updated. */
    suspend fun toggle(track: PlayableTrack): Boolean =
        likedSongsManager.toggle(track.toGeneratedTrack())

    /** Idempotent like for artwork double-tap: it never unlikes. */
    suspend fun like(track: PlayableTrack): Boolean =
        likedSongsManager.like(track.toGeneratedTrack())

    /** Idempotent media rating / explicit like command. */
    suspend fun setLiked(track: PlayableTrack, liked: Boolean): Boolean =
        likedSongsManager.setLiked(track.toGeneratedTrack(), liked)

    fun canUseYouTubeLike(track: PlayableTrack?): Boolean =
        track != null && ytAuth.connection.value.isConnected && youTubeIdOf(track) != null

    private fun youTubeIdOf(track: PlayableTrack): String? =
        track.videoId?.takeIf { it.isNotBlank() } ?: track.toGeneratedTrack().youtubeVideoIdOrNull()
}
