package ddwu.com.mobile.enco

import android.app.Application
import androidx.room.Room
import ddwu.com.mobile.enco.data.EncoDatabase
import ddwu.com.mobile.enco.data.PlaceRepository
import ddwu.com.mobile.enco.data.RecordPhotoRepository
import ddwu.com.mobile.enco.data.RecordRepository

class EncoApplication : Application() {

    val photoRepository by lazy { RecordPhotoRepository(this) }

    val placeRepository by lazy { PlaceRepository(this) }

    val recordRepository by lazy {
        val database = Room
            .databaseBuilder(this, EncoDatabase::class.java, "enco.db")
            .build()
        RecordRepository(database.recordDao())
    }
}
