package com.maxrave.domain.repository

import com.maxrave.domain.data.entities.ArtistEntity
import com.maxrave.domain.data.entities.PlaylistEntity
import com.maxrave.domain.data.entities.SongEntity
import com.maxrave.domain.data.entities.YourYouTubePlaylistList
import com.maxrave.domain.data.model.browse.playlist.PlaylistBrowse
import com.maxrave.domain.data.model.searchResult.playlists.PlaylistsResult
import com.maxrave.domain.data.type.ChartItem
import com.maxrave.domain.data.type.PlaylistType
import com.maxrave.domain.utils.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface PlaylistRepository {
    fun getAllPlaylists(limit: Int): Flow<List<PlaylistEntity>>

    fun getPlaylist(id: String): Flow<PlaylistEntity?>

    fun getLikedPlaylists(): Flow<List<PlaylistEntity>>

    suspend fun insertPlaylist(playlistEntity: PlaylistEntity)

    suspend fun insertAndReplacePlaylist(playlistEntity: PlaylistEntity)

    suspend fun insertRadioPlaylist(playlistEntity: PlaylistEntity)

    suspend fun updatePlaylistLiked(
        playlistId: String,
        likeStatus: Int,
    )

    suspend fun updatePlaylistInLibrary(
        inLibrary: LocalDateTime,
        playlistId: String,
    )

    suspend fun updatePlaylistDownloadState(
        playlistId: String,
        downloadState: Int,
    )

    fun getAllDownloadedPlaylist(): Flow<List<PlaylistType>>

    fun getAllDownloadingPlaylist(): Flow<List<PlaylistType>>

    fun getRadio(
        radioId: String,
        defaultDescription: String,
        radioString: String,
        viewString: String,
        originalTrack: SongEntity? = null,
        artist: ArtistEntity? = null,
    ): Flow<Resource<Pair<PlaylistBrowse, String?>>>

    fun getRDATRadioData(
        radioId: String,
        viewString: String,
    ): Flow<Resource<Pair<PlaylistBrowse, String?>>>

    fun getFullPlaylistData(
        playlistId: String,
        viewString: String,
    ): Flow<Resource<PlaylistBrowse>>

    fun getPlaylistData(
        playlistId: String,
        viewString: String,
    ): Flow<Resource<Pair<PlaylistBrowse, String?>>>

    fun getLibraryPlaylist(): Flow<List<PlaylistsResult>?>

    fun getMixedForYou(): Flow<Resource<List<PlaylistsResult>>>

    /**
     * Loads every entry in a YouTube playlist together with its unique setVideoId.
     * setVideoId is required because a playlist may contain the same video more than once.
     */
    suspend fun getYouTubePlaylistFullTracksWithSetVideoId(
        playlistId: String,
    ): Result<List<Pair<com.maxrave.domain.data.model.browse.album.Track, String>>>

    /**
     * Loads every playlist entry in the same order shown by the playlist page,
     * while retaining each entry's unique setVideoId for safe remote edits.
     */
    suspend fun getYouTubePlaylistDisplayOrderedTracksWithSetVideoId(
        playlistId: String,
        viewString: String,
    ): Result<List<Pair<com.maxrave.domain.data.model.browse.album.Track, String>>>

    /** Removes one exact playlist entry, including duplicate-video entries. */
    suspend fun removeYouTubePlaylistItem(
        playlistId: String,
        videoId: String,
        setVideoId: String,
    ): Result<Int>

    /**
     * Moves one playlist entry before [successorSetVideoId], or to the end when it is null.
     */
    suspend fun moveYouTubePlaylistItem(
        playlistId: String,
        setVideoId: String,
        successorSetVideoId: String?,
    ): Result<Int>

    /**
     * Replaces the complete playlist order in one remote edit request.
     * IDs must be unique and supplied in desired top-to-bottom order.
     */
    suspend fun reorderYouTubePlaylistItems(
        playlistId: String,
        orderedSetVideoIds: List<String>,
    ): Result<Int>

    /** Adds a video and returns the unique setVideoId assigned by YouTube. */
    suspend fun addYouTubePlaylistItem(
        playlistId: String,
        videoId: String,
    ): Result<String>

    fun updateYourYouTubePlaylistTitle(
        playlistId: String,
        newTitle: String,
    ): Flow<Resource<String>>

    suspend fun insertYourYouTubePlaylist(yourYouTubePlaylist: YourYouTubePlaylistList)

    /**
     * @param emailPageId = $email_$pageId
     */
    fun getYourYouTubePlaylistList(emailPageId: String): Flow<YourYouTubePlaylistList?>

    suspend fun deleteAllYourYouTubePlaylist()

    /**
     * @return Country Code -> YouTube Music Playlist ID
     */
    fun getChartPlaylist(): Flow<Resource<List<ChartItem>>>
}