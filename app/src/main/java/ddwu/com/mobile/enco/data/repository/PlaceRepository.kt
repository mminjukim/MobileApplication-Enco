package ddwu.com.mobile.enco.data.repository

import android.content.Context
import android.content.pm.PackageManager
import com.google.android.libraries.places.api.Places
import com.google.android.libraries.places.api.model.Place
import com.google.android.libraries.places.api.net.FetchPlaceRequest
import com.google.android.libraries.places.api.net.SearchByTextRequest
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

data class PlaceSearchResult(
    val id: String,
    val name: String,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
)

class PlaceRepository(context: Context) {

    private val applicationContext = context.applicationContext

    private val client by lazy {
        if (!Places.isInitialized()) {
            @Suppress("DEPRECATION")
            val apiKey = applicationContext.packageManager.getApplicationInfo(
                applicationContext.packageName, PackageManager.GET_META_DATA
            ).metaData?.getString("com.google.android.geo.API_KEY").orEmpty()
            Places.initializeWithNewPlacesApiEnabled(applicationContext, apiKey)
        }
        Places.createClient(applicationContext)
    }

    suspend fun getPlace(placeId: String): PlaceSearchResult? {
        val request = FetchPlaceRequest.newInstance(
            placeId,
            listOf(Place.Field.DISPLAY_NAME, Place.Field.FORMATTED_ADDRESS, Place.Field.LOCATION)
        )
        val place = suspendCancellableCoroutine<Place> { continuation ->
            client.fetchPlace(request)
                .addOnSuccessListener { continuation.resume(it.place) }
                .addOnFailureListener { continuation.resumeWithException(it) }
                .addOnCanceledListener { continuation.cancel() }
        }
        val point = place.location ?: return null
        return PlaceSearchResult(
            placeId,
            place.displayName ?: place.formattedAddress.orEmpty(),
            place.formattedAddress,
            point.latitude,
            point.longitude
        )
    }

    // 구글맵 Places api 검색
    suspend fun search(query: String): List<PlaceSearchResult> {
        val request = SearchByTextRequest.builder(
            query,
            listOf(
                Place.Field.ID,
                Place.Field.DISPLAY_NAME,
                Place.Field.FORMATTED_ADDRESS,
                Place.Field.LOCATION
            )
        ).setMaxResultCount(8).build()
        val places = suspendCancellableCoroutine<List<Place>> { continuation ->
            client.searchByText(request)
                .addOnSuccessListener { continuation.resume(it.places) }
                .addOnFailureListener { continuation.resumeWithException(it) }
                .addOnCanceledListener { continuation.cancel() }
        }
        return places.mapNotNull { place ->
            val id = place.id?.takeIf { it.isNotBlank() } ?: return@mapNotNull null
            val point = place.location ?: return@mapNotNull null
            PlaceSearchResult(
                id = id,
                name = place.displayName ?: place.formattedAddress.orEmpty(),
                address = place.formattedAddress,
                latitude = point.latitude,
                longitude = point.longitude
            )
        }
    }
}
