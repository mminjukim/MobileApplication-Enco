package ddwu.com.mobile.enco.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    primaryKeys = ["recordId", "trackId"],
    foreignKeys = [
        ForeignKey(
            entity = Record::class,
            parentColumns = ["id"],
            childColumns = ["recordId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["recordId", "position"], unique = true)]
)
data class RecordTrack(
    val recordId: Int,
    val trackId: String,
    val trackName: String,
    val artistName: String,
    val imageUrl: String?,
    val position: Int,
) {
    companion object {
        const val MAX_TRACKS = 20
    }
}
