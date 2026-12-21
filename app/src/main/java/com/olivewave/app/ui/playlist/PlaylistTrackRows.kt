package com.olivewave.app.ui.playlist

import com.olivewave.app.data.generate.GeneratedTrack
import java.text.Collator
import java.util.Locale

/** m:ss for a single track, the Cadence metadata format. Empty when unknown. */
internal fun formatTrackDuration(ms: Long): String {
    if (ms <= 0L) return ""
    val totalSeconds = ms / 1000
    return String.format(Locale.US, "%d:%02d", totalSeconds / 60, totalSeconds % 60)
}

/** "1 hr 28 min" style total for a playlist header; empty when duration is unknown. */
internal fun formatPlaylistDuration(ms: Long): String {
    if (ms <= 0L) return ""
    val totalMinutes = ms / 60_000
    val hours = totalMinutes / 60
    val minutes = totalMinutes % 60
    return when {
        hours > 0 && minutes > 0 -> "$hours hr $minutes min"
        hours > 0 -> "$hours hr"
        else -> "$minutes min"
    }
}

// Keep source indices through sorting/filtering: a song may occur more than once.
internal fun playlistTrackDisplayIndices(
    tracks: List<GeneratedTrack>,
    folderTracks: List<GeneratedTrack>,
    sort: PlaylistTrackSort,
    ascending: Boolean,
    query: String,
    // YouTube's Liked Music arrives newest-first; every other playlist appends new songs.
    newestFirst: Boolean = false,
): List<Int> {
    val visible = folderTracks.toHashSet()
    val indices = tracks.indices.filter { tracks[it] in visible }
    // Locale collation so "Émile" sorts with "E", like YouTube Music; unknowns always last.
    val collator = Collator.getInstance().apply { strength = Collator.PRIMARY }
    fun by(text: (GeneratedTrack) -> String): Comparator<Int> =
        Comparator { a, b ->
            val sa = text(tracks[a]).trim()
            val sb = text(tracks[b]).trim()
            val c = collator.compare(sa, sb)
            if (c != 0) c else sa.compareTo(sb, ignoreCase = true).let { if (it != 0) it else sa.compareTo(sb) }
        }
    val sorted = when (sort) {
        PlaylistTrackSort.CUSTOM -> if (ascending) indices else indices.reversed()
        PlaylistTrackSort.DATE_ADDED -> if (ascending != newestFirst) indices else indices.reversed()
        PlaylistTrackSort.NAME -> indices.sortedWith(
            (by { it.name }.thenComparing(by { it.artist })).let { if (ascending) it else it.reversed() }
        )
        PlaylistTrackSort.ARTIST -> indices.sortedWith(
            (by { it.artist }.thenComparing(by { it.name })).let { if (ascending) it else it.reversed() }
        )
        PlaylistTrackSort.PLAY_TIME -> indices.sortedWith(
            compareBy<Int> { (tracks[it].durationMs ?: 0L) <= 0L }
                .then(compareBy<Int> { tracks[it].durationMs ?: 0L }.let { if (ascending) it else it.reversed() })
                .thenComparing(by { it.name }),
        )
    }
    if (query.isBlank()) return sorted
    val clean = query.lowercase()
    return sorted.filter { tracks[it].name.lowercase().contains(clean) || tracks[it].artist.lowercase().contains(clean) }
}

internal fun selectedPlaylistTrackIndex(tracks: List<GeneratedTrack>, sourceIndex: Int, selected: GeneratedTrack): Int? {
    fun GeneratedTrack.matchesSelected() = this == selected || (selected.url.isNotBlank() && url == selected.url)
    if (tracks.getOrNull(sourceIndex)?.matchesSelected() == true) return sourceIndex
    return tracks.indexOf(selected).takeIf { it >= 0 }
        ?: tracks.indexOfFirst { it.matchesSelected() }.takeIf { it >= 0 }
}
