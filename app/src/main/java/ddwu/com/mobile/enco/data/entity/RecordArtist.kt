package ddwu.com.mobile.enco.data.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index

@Entity(
    primaryKeys = ["recordId", "artistId"],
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
data class RecordArtist(
    val recordId: Int,
    val artistId: String,
    val artistName: String,
    val imageUrl: String?,
    val position: Int,
)
