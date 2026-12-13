package com.maxrave.data.repository

import com.maxrave.domain.data.entities.analytics.query.ArtistFirstPlay
import com.maxrave.domain.data.entities.analytics.query.SongPlaySample
import com.maxrave.domain.data.model.analytics.ListeningMilestone
import com.maxrave.domain.data.model.analytics.ListeningYear
import kotlinx.datetime.LocalDate

internal val MINUTE_MILESTONES = listOf(1_000L, 5_000L, 10_000L, 25_000L, 50_000L, 100_000L)
internal val SONG_MILESTONES = listOf(100L, 250L, 500L, 1_000L, 2_500L, 5_000L)
internal val ARTIST_MILESTONES = listOf(50L, 100L, 250L, 500L, 1_000L)

/** Builds daily play counts and yearly listening milestones from chronological events. */
internal fun listeningYearOf(
    year: Int,
    plays: List<SongPlaySample>,
    artistFirstPlays: List<ArtistFirstPlay>,
): ListeningYear {
    val playsByDay = LinkedHashMap<LocalDate, Int>()
    val minuteSteps = ArrayList<Pair<LocalDate, Long>>(plays.size)
    val songSteps = ArrayList<Pair<LocalDate, Long>>()
    val songs = HashSet<String>()
    var seconds = 0L
    plays.forEach { play ->
        val day = play.timestamp.date
        playsByDay[day] = (playsByDay[day] ?: 0) + 1
        seconds += play.listenedSecond
        minuteSteps += day to seconds / 60
        if (songs.add(play.videoId)) songSteps += day to songs.size.toLong()
    }
    val artistSteps = artistFirstPlays.mapIndexed { index, artist -> artist.timestamp.date to index + 1L }
    return ListeningYear(
        year = year,
        playsByDay = playsByDay,
        milestones = listOf(
            milestoneOf(ListeningMilestone.Kind.MINUTES, MINUTE_MILESTONES, minuteSteps),
            milestoneOf(ListeningMilestone.Kind.SONGS, SONG_MILESTONES, songSteps),
            milestoneOf(ListeningMilestone.Kind.ARTISTS, ARTIST_MILESTONES, artistSteps),
        ),
    )
}

internal fun milestoneOf(
    kind: ListeningMilestone.Kind,
    thresholds: List<Long>,
    steps: List<Pair<LocalDate, Long>>,
): ListeningMilestone {
    val total = steps.lastOrNull()?.second ?: 0L
    val reached = thresholds.lastOrNull { it <= total }
    return ListeningMilestone(
        kind = kind,
        total = total,
        reached = reached,
        reachedOn = reached?.let { threshold -> steps.first { it.second >= threshold }.first },
        next = thresholds.firstOrNull { it > total },
    )
}
