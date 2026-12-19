package ddwu.com.mobile.enco.data

import androidx.room.Database
import androidx.room.RoomDatabase
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordArtist
import ddwu.com.mobile.enco.data.entity.RecordTrack

@Database(entities = [Record::class, RecordTrack::class, RecordArtist::class], version = 3)
abstract class EncoDatabase : RoomDatabase() {

    abstract fun recordDao(): RecordDao
}
