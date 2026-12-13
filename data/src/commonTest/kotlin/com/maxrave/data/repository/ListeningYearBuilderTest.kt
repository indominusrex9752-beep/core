package com.maxrave.data.repository

import com.maxrave.domain.data.entities.analytics.query.ArtistFirstPlay
import com.maxrave.domain.data.entities.analytics.query.SongPlaySample
import com.maxrave.domain.data.model.analytics.ListeningMilestone
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ListeningYearBuilderTest {
    private fun play(videoId: String, day: Int, seconds: Long) =
        SongPlaySample(videoId, LocalDateTime(2026, 3, day, 20, 0), 200, seconds)

    @Test
    fun playsAreCountedPerLocalDay() {
        val year = listeningYearOf(2026, listOf(play("a", 1, 60), play("b", 1, 60), play("a", 2, 60)), emptyList())
        assertEquals(mapOf(LocalDate(2026, 3, 1) to 2, LocalDate(2026, 3, 2) to 1), year.playsByDay)
        assertEquals(3, year.plays)
        assertEquals(2, year.activeDays)
    }

    @Test
    fun milestoneIsDatedByThePlayThatPassedIt() {
        val plays = (1..3).map { play("s$it", it, 600L * 60) }
        val minutes = listeningYearOf(2026, plays, emptyList()).milestones.first { it.kind == ListeningMilestone.Kind.MINUTES }
        assertEquals(1_800L, minutes.total)
        assertEquals(1_000L, minutes.reached)
        assertEquals(LocalDate(2026, 3, 2), minutes.reachedOn)
        assertEquals(5_000L, minutes.next)
    }

    @Test
    fun aSongPlayedAgainDoesNotCountTwice() {
        val plays = (1..120).map { play("s${it % 100}", 1 + it / 10, 60) }
        val songs = listeningYearOf(2026, plays, emptyList()).milestones.first { it.kind == ListeningMilestone.Kind.SONGS }
        assertEquals(100L, songs.total)
        assertEquals(100L, songs.reached)
    }

    @Test
    fun belowFirstThresholdNothingIsReached() {
        val artists = (1..10).map { ArtistFirstPlay("UC$it", LocalDateTime(2026, 1, it, 9, 0)) }
        val milestone = listeningYearOf(2026, emptyList(), artists).milestones.first { it.kind == ListeningMilestone.Kind.ARTISTS }
        assertEquals(10L, milestone.total)
        assertNull(milestone.reached)
        assertNull(milestone.reachedOn)
        assertEquals(50L, milestone.next)
    }
}
