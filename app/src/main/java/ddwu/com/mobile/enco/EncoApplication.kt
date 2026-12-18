package ddwu.com.mobile.enco

import android.app.Application
import androidx.room.Room
import ddwu.com.mobile.enco.data.EncoDatabase
import ddwu.com.mobile.enco.data.RecordRepository

class EncoApplication : Application() {
    val recordRepository by lazy {
        val database = Room.databaseBuilder(this, EncoDatabase::class.java, "enco.db").build()
        RecordRepository(database.recordDao())
    }
}
