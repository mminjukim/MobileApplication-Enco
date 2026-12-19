package ddwu.com.mobile.enco.data

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Relation
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordArtist
import ddwu.com.mobile.enco.data.entity.RecordTrack
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecordDao {

    @Insert
    protected abstract suspend fun insertRecord(record: Record): Long

    @Insert
    protected abstract suspend fun insertTracks(tracks: List<RecordTrack>)

    @Insert
    protected abstract suspend fun insertArtists(artists: List<RecordArtist>)

    @Transaction
    open suspend fun insertRecordWithDetails(
        record: Record,
        artists: List<RecordArtist>,
        tracks: List<RecordTrack>
    ): Int {
        val recordId = insertRecord(record).toInt()

        val newArtists = artists.mapIndexed { index, artist ->
            artist.copy(
                recordId = recordId,
                position = index
            )
        }
        val newTracks = tracks.mapIndexed { index, track ->
            track.copy(
                recordId = recordId,
                position = index
            )
        }

        insertArtists(newArtists)
        insertTracks(newTracks)

        return recordId
    }

    @Update
    protected abstract suspend fun updateRecord(record: Record): Int

    @Query("DELETE FROM RecordArtist WHERE recordId = :recordId")
    protected abstract suspend fun deleteArtists(recordId: Int)

    @Query("DELETE FROM RecordTrack WHERE recordId = :recordId")
    protected abstract suspend fun deleteTracks(recordId: Int)

    @Transaction
    open suspend fun updateRecordWithDetails(
        record: Record,
        artists: List<RecordArtist>,
        tracks: List<RecordTrack>
    ): Int {
        check(updateRecord(record) == 1) { "수정할 기록을 찾을 수 없습니다." }
        deleteArtists(record.id)
        deleteTracks(record.id)
        insertArtists(artists.mapIndexed { index, artist ->
            artist.copy(recordId = record.id, position = index)
        })
        insertTracks(tracks.mapIndexed { index, track ->
            track.copy(recordId = record.id, position = index)
        })
        return record.id
    }

    @Transaction
    @Query("SELECT * FROM `Record` ORDER BY performanceDate DESC, id DESC")
    abstract fun observeRecords(): Flow<List<RecordWithArtists>>

    @Query("SELECT trackId FROM RecordTrack WHERE recordId = :recordId ORDER BY position")
    abstract suspend fun getTrackIds(recordId: Int): List<String>

    @Query("DELETE FROM Record WHERE id = :recordId")
    abstract suspend fun deleteRecord(recordId: Int)
}


data class RecordWithArtists(
    @Embedded val record: Record,
    @Relation(parentColumn = "id", entityColumn = "recordId")
    val artists: List<RecordArtist>,
)
