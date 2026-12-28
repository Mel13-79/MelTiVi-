package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

/**
 * Объект доступа к данным Room для плейлистов, групп, каналов и кэшированного телегида (EPG).
 */
@Dao
interface MelTiViDao {

    // --- Плейлисты ---

    @Query("SELECT * FROM playlists ORDER BY updated_at DESC, id DESC")
    fun observePlaylists(): Flow<List<PlaylistEntity>>

    @Query("SELECT * FROM playlists WHERE id = :playlistId LIMIT 1")
    suspend fun getPlaylistById(playlistId: Long): PlaylistEntity?

    @Query("SELECT * FROM playlists ORDER BY updated_at DESC, id DESC LIMIT 1")
    suspend fun getFirstPlaylist(): PlaylistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlaylist(playlist: PlaylistEntity): Long

    @Update
    suspend fun updatePlaylist(playlist: PlaylistEntity)

    @Query("UPDATE playlists SET name = :name, url = :url, epg_url = :epgUrl WHERE id = :playlistId")
    suspend fun updatePlaylistSettings(playlistId: Long, name: String, url: String, epgUrl: String?)

    @Query("UPDATE playlists SET epg_updated_at = :epgUpdatedAt WHERE id = :playlistId")
    suspend fun updatePlaylistEpgTimestamp(playlistId: Long, epgUpdatedAt: Long)

    @Query("DELETE FROM playlists WHERE id = :playlistId")
    suspend fun deletePlaylistById(playlistId: Long)

    // --- Группы каналов ---

    @Query("SELECT * FROM channel_groups WHERE playlist_id = :playlistId ORDER BY sort_order ASC")
    fun observeGroups(playlistId: Long): Flow<List<ChannelGroupEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGroups(groups: List<ChannelGroupEntity>): List<Long>

    @Query("DELETE FROM channel_groups WHERE playlist_id = :playlistId")
    suspend fun deleteGroupsByPlaylist(playlistId: Long)

    @Query("UPDATE channel_groups SET is_visible = :visible WHERE id = :groupId")
    suspend fun setGroupVisible(groupId: Long, visible: Boolean)

    // --- Каналы ---

    @Query("SELECT * FROM channels WHERE playlist_id = :playlistId ORDER BY sort_order ASC")
    fun observeChannels(playlistId: Long): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE playlist_id = :playlistId ORDER BY sort_order ASC")
    suspend fun getChannelsSync(playlistId: Long): List<ChannelEntity>

    @Query("SELECT * FROM channels WHERE playlist_id = :playlistId AND is_favorite = 1 ORDER BY sort_order ASC")
    fun observeFavoriteChannels(playlistId: Long): Flow<List<ChannelEntity>>

    @Query("SELECT * FROM channels WHERE id = :channelId LIMIT 1")
    suspend fun getChannelById(channelId: Long): ChannelEntity?

    @Query("SELECT stream_url FROM channels WHERE playlist_id = :playlistId AND is_favorite = 1")
    suspend fun getFavoriteStreamUrls(playlistId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChannels(channels: List<ChannelEntity>): List<Long>

    @Query("DELETE FROM channels WHERE playlist_id = :playlistId")
    suspend fun deleteChannelsByPlaylist(playlistId: Long)

    @Query("UPDATE channels SET logo_url = :logoUrl WHERE id = :channelId AND (logo_url IS NULL OR logo_url = '')")
    suspend fun setLogoIfEmpty(channelId: Long, logoUrl: String)

    @Query("UPDATE channels SET is_favorite = :isFavorite WHERE id = :channelId")
    suspend fun updateFavorite(channelId: Long, isFavorite: Boolean)

    // --- Телегид (EPG) ---

    @Query("SELECT * FROM epg_programs WHERE playlist_id = :playlistId AND end_time_ms >= :startTimeMs AND start_time_ms <= :endTimeMs ORDER BY start_time_ms ASC")
    fun observeEpgPrograms(playlistId: Long, startTimeMs: Long, endTimeMs: Long): Flow<List<EpgProgramEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEpgPrograms(programs: List<EpgProgramEntity>)

    @Query("DELETE FROM epg_programs WHERE playlist_id = :playlistId")
    suspend fun deleteEpgByPlaylist(playlistId: Long)

    @Query("SELECT COUNT(*) FROM epg_programs")
    suspend fun getEpgProgramCount(): Long

    @Query("SELECT COALESCE(SUM(LENGTH(CAST(title AS BLOB)) + COALESCE(LENGTH(CAST(description AS BLOB)), 0) + COALESCE(LENGTH(CAST(category AS BLOB)), 0) + 120), 0) FROM epg_programs")
    suspend fun getEpgSizeBytes(): Long

    @Query("SELECT COALESCE(AVG(LENGTH(description)), 0) FROM epg_programs")
    suspend fun getEpgAvgDescLength(): Double

    @Query("SELECT COUNT(*) FROM (SELECT channel_id, start_time_ms, COUNT(*) c FROM epg_programs GROUP BY channel_id, start_time_ms HAVING c > 1)")
    suspend fun getEpgDuplicateGroups(): Long

    @Query("DELETE FROM epg_programs WHERE playlist_id = :playlistId AND end_time_ms < :currentTimeMs")
    suspend fun deleteOldEpgByPlaylist(playlistId: Long, currentTimeMs: Long)

    /**
     * Полностью заменяет кэшированный телегид для плейлиста в одной транзакции.
     */
    @Transaction
    suspend fun replaceEpgForPlaylist(
        playlistId: Long,
        programs: List<EpgProgramEntity>,
        updatedAt: Long
    ) {
        deleteEpgByPlaylist(playlistId)
        programs.chunked(500).forEach { chunk ->
            insertEpgPrograms(chunk)
        }
        updatePlaylistEpgTimestamp(playlistId, updatedAt)
    }

    /**
     * Полностью заменяет группы и каналы плейлиста в одной транзакции.
     * Пакетная вставка безопасно работает на списках из тысяч каналов.
     */
    @Transaction
    suspend fun replacePlaylistContent(
        playlist: PlaylistEntity,
        groupsWithChannels: List<Pair<ChannelGroupEntity, List<ChannelEntity>>>
    ): Long {
        val playlistId = if (playlist.id == 0L) {
            insertPlaylist(playlist)
        } else {
            updatePlaylist(playlist)
            deleteChannelsByPlaylist(playlist.id)
            deleteGroupsByPlaylist(playlist.id)
            playlist.id
        }

        val groupEntities = groupsWithChannels.map { (group, _) ->
            group.copy(playlistId = playlistId)
        }
        val insertedGroupIds = insertGroups(groupEntities)

        val allChannels = ArrayList<ChannelEntity>(playlist.channelCount)
        groupsWithChannels.forEachIndexed { index, (_, channels) ->
            val groupId = insertedGroupIds[index]
            channels.forEach { channel ->
                allChannels.add(
                    channel.copy(
                        playlistId = playlistId,
                        groupId = groupId
                    )
                )
            }
        }

        // Разбиваем вставку на порции по 500 каналов для стабильной работы SQLite на больших плейлистах
        allChannels.chunked(500).forEach { chunk ->
            insertChannels(chunk)
        }

        return playlistId
    }
}
