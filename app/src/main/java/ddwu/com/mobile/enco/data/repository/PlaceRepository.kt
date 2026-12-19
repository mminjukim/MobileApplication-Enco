package ddwu.com.mobile.enco.data.repository

import ddwu.com.mobile.enco.data.datasource.PlaceRemoteDataSource

data class PlaceSearchResult(
    val id: String,
    val name: String,
    val address: String?,
    val latitude: Double,
    val longitude: Double,
)

class PlaceRepository(private val remoteDataSource: PlaceRemoteDataSource) {
    suspend fun getPlace(placeId: String): PlaceSearchResult? = remoteDataSource.getPlace(placeId)

    suspend fun search(query: String): List<PlaceSearchResult> = remoteDataSource.search(query)
}
