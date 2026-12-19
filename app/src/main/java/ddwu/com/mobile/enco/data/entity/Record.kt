package ddwu.com.mobile.enco.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class Record(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val performanceDate: String, // yyyy-MM-dd
    val imageUri: String? = null,
    val venueName: String? = null,
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rating: Int = 0,
    val review: String = "",
    val placeId: String? = null,
)
