package ddwu.com.mobile.enco.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordArtist
import ddwu.com.mobile.enco.data.entity.RecordTrack
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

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

    @Query("SELECT * FROM `Record` ORDER BY id DESC")
    protected abstract suspend fun getRecords(): List<Record>

    @Query("SELECT * FROM `Record` WHERE id = :recordId")
    protected abstract suspend fun getRecord(recordId: Int): Record?

    @Query("SELECT * FROM RecordArtist ORDER BY recordId, position")
    protected abstract suspend fun getAllArtists(): List<RecordArtist>

    @Query("SELECT * FROM RecordArtist WHERE recordId = :recordId ORDER BY position")
    protected abstract suspend fun getArtists(recordId: Int): List<RecordArtist>

    @Query("SELECT * FROM RecordTrack WHERE recordId = :recordId ORDER BY position")
    protected abstract suspend fun getTracks(recordId: Int): List<RecordTrack>

    @Transaction
    protected open suspend fun loadRecords(): List<RecordWithArtists> {
        val records = getRecords()
        val artistsByRecord = getAllArtists().groupBy { it.recordId }
        return records.map { record ->
            RecordWithArtists(record, artistsByRecord[record.id].orEmpty())
        }
    }

    @Transaction
    protected open suspend fun loadRecord(recordId: Int): RecordWithDetails? {
        val record = getRecord(recordId) ?: return null
        return RecordWithDetails(record, getArtists(recordId), getTracks(recordId))
    }

    // Each ID query watches for record changes. The loaders then read the full data in a transaction.
    @Query("SELECT id FROM `Record`")
    protected abstract fun observeRecordIds(): Flow<List<Int>>

    @Query("SELECT id FROM `Record` WHERE id = :recordId")
    protected abstract fun observeRecordId(recordId: Int): Flow<Int?>

    fun observeRecords(): Flow<List<RecordWithArtists>> =
        observeRecordIds().map { loadRecords() }

    fun observeRecord(recordId: Int): Flow<RecordWithDetails?> =
        observeRecordId(recordId).map { loadRecord(recordId) }

    @Query("SELECT trackId FROM RecordTrack WHERE recordId = :recordId ORDER BY position")
    abstract suspend fun getTrackIds(recordId: Int): List<String>

    @Query("DELETE FROM Record WHERE id = :recordId")
    abstract suspend fun deleteRecord(recordId: Int)
}


data class RecordWithArtists(
    val record: Record,
    val artists: List<RecordArtist>,
)

data class RecordWithDetails(
    val record: Record,
    val artists: List<RecordArtist>,
    val tracks: List<RecordTrack>,
)
