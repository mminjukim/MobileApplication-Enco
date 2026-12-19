package ddwu.com.mobile.enco.data.datasource

import ddwu.com.mobile.enco.data.RecordDao
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordArtist
import ddwu.com.mobile.enco.data.entity.RecordTrack

class RecordLocalDataSource(private val dao: RecordDao) {
    suspend fun insertRecordWithDetails(
        record: Record,
        artists: List<RecordArtist>,
        tracks: List<RecordTrack>
    ): Int = dao.insertRecordWithDetails(record, artists, tracks)

    suspend fun updateRecordWithDetails(
        record: Record,
        artists: List<RecordArtist>,
        tracks: List<RecordTrack>
    ): Int = dao.updateRecordWithDetails(record, artists, tracks)

    fun observeRecord(recordId: Int) = dao.observeRecord(recordId)

    fun observeRecords() = dao.observeRecords()

    suspend fun deleteRecord(recordId: Int) = dao.deleteRecord(recordId)
}
