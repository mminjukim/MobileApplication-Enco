package ddwu.com.mobile.enco.data.repository

import ddwu.com.mobile.enco.data.datasource.RecordLocalDataSource
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordArtist
import ddwu.com.mobile.enco.data.entity.RecordTrack
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.Track

class RecordRepository(private val localDataSource: RecordLocalDataSource) {

    suspend fun addRecord(
        record: Record,
        artists: List<Artist> = emptyList(),
        tracks: List<Track> = emptyList(),
        editExisting: Boolean = false
    ): Int {
        if (tracks.size > RecordTrack.MAX_TRACKS) {
            throw IllegalArgumentException("최대 ${RecordTrack.MAX_TRACKS}곡까지 등록할 수 있습니다.")
        }
        if (tracks.distinctBy { it.id }.size != tracks.size) {
            throw IllegalArgumentException("같은 곡을 중복 등록할 수 없습니다.")
        }
        if (artists.distinctBy { it.id }.size != artists.size) {
            throw IllegalArgumentException("같은 아티스트를 중복 등록할 수 없습니다.")
        }

        val recordArtists = artists.map { artist ->
            RecordArtist(
                recordId = 0,
                artistId = artist.id,
                artistName = artist.name,
                imageUrl = artist.images?.lastOrNull()?.url,
                position = 0
            )
        }
        val recordTracks = tracks.map { track ->
            RecordTrack(
                recordId = 0,
                trackId = track.id,
                trackName = track.name,
                artistName = track.artists.joinToString(", ") { it.name },
                imageUrl = track.album.images.lastOrNull()?.url,
                position = 0
            )
        }

        if (editExisting) {
            return localDataSource.updateRecordWithDetails(record, recordArtists, recordTracks)
        }

        return localDataSource.insertRecordWithDetails(
            record = record,
            artists = recordArtists,
            tracks = recordTracks,
        )
    }

    fun observeRecord(recordId: Int) = localDataSource.observeRecord(recordId)

    fun observeRecords() = localDataSource.observeRecords()
    
    suspend fun deleteRecord(recordId: Int) = localDataSource.deleteRecord(recordId)
}
