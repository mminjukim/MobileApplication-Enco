package ddwu.com.mobile.enco.data.repository

import ddwu.com.mobile.enco.data.datasource.MusicRemoteDataSource
import ddwu.com.mobile.enco.network.ApiResult
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.MusicApiService.SearchType
import ddwu.com.mobile.enco.network.Track
import ddwu.com.mobile.enco.network.apiCall

class MusicRepository(private val remoteDataSource: MusicRemoteDataSource) {

    suspend fun searchArtists(query: String): ApiResult<List<Artist>> = apiCall {
        remoteDataSource.search(query, SearchType.ARTIST).artists?.items.orEmpty()
    }

    suspend fun searchTracks(query: String): ApiResult<List<Track>> = apiCall {
        remoteDataSource.search(query, SearchType.TRACK).tracks?.items.orEmpty()
    }
}
