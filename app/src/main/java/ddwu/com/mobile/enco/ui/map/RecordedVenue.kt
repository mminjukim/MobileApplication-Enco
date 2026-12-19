package ddwu.com.mobile.enco.ui.map

import com.google.android.gms.maps.model.LatLng
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import kotlinx.coroutines.CancellationException

data class RecordedVenue(
    val placeId: String?,
    val name: String,
    val address: String?,
    val coordinate: LatLng?
) {
    companion object {
        fun fromRecord(record: Record): RecordedVenue? {
            val placeId = record.placeId?.takeIf { it.isNotBlank() }
            val coordinate = if (record.latitude != null && record.longitude != null) {
                LatLng(record.latitude, record.longitude)
            } else null
            if (placeId == null && coordinate == null && record.venueName.isNullOrBlank() &&
                record.address.isNullOrBlank()
            ) return null

            return RecordedVenue(placeId, record.venueName.orEmpty(), record.address, coordinate)
        }
    }
}

internal data class MapVenue(
    val key: String,
    val name: String,
    val address: String?,
    val coordinate: LatLng,
    val recordCount: Int
)

internal suspend fun resolveMapVenues(
    records: List<RecordedVenue>,
    getPlace: suspend (String) -> PlaceSearchResult?
): List<MapVenue> {
    val recordsByVenue = records.groupBy { venue ->
        val placeId = venue.placeId
        if (placeId != null) {
            "place:$placeId"
        } else {
            val venueLabel = venue.name.ifBlank { venue.address.orEmpty() }
            "saved:${venue.coordinate}:$venueLabel"
        }
    }
    val mapVenues = mutableListOf<MapVenue>()
    for ((venueKey, venueRecords) in recordsByVenue) {
        val savedVenue = venueRecords.firstOrNull { it.coordinate != null } ?: venueRecords.first()
        val placeId = savedVenue.placeId
        val place = if (savedVenue.coordinate == null && placeId != null) {
            try {
                getPlace(placeId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        } else null

        val coordinate = if (place != null) {
            LatLng(place.latitude, place.longitude)
        } else {
            savedVenue.coordinate ?: continue
        }
        val placeName = place?.name
        val venueName = if (placeName.isNullOrBlank()) {
            savedVenue.name.ifBlank { "공연장" }
        } else {
            placeName
        }
        mapVenues.add(
            MapVenue(
                key = venueKey,
                name = venueName,
                address = place?.address ?: savedVenue.address,
                coordinate = coordinate,
                recordCount = venueRecords.size
            )
        )
    }
    return mapVenues
}
