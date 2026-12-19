package ddwu.com.mobile.enco.data.datasource

import android.util.Base64
import ddwu.com.mobile.enco.BuildConfig
import ddwu.com.mobile.enco.network.MusicApiService.SearchType
import ddwu.com.mobile.enco.network.RetrofitClient
import ddwu.com.mobile.enco.network.SearchResponse
import ddwu.com.mobile.enco.network.TokenResponse

class MusicRemoteDataSource {

    private var accessToken: String? = null
    private var expiresAt: Long = 0L

    suspend fun search(query: String, type: SearchType): SearchResponse {
        return RetrofitClient.searchService.search(
            auth = "Bearer ${getValidAccessToken()}",
            query = query,
            type = type.value
        )
    }

    // 이전 토큰이 만료되면 새로 발급
    private suspend fun getValidAccessToken(): String {
        val now = System.currentTimeMillis()
        val expired = (expiresAt - 60_000L <= now)
        val cachedToken = accessToken

        if (cachedToken == null || expired) {
            val tokenResponse = requestAccessToken()
            accessToken = tokenResponse.accessToken
            expiresAt = tokenResponse.expiresIn * 1_000L + now
            return tokenResponse.accessToken
        } else {
            return cachedToken
        }
    }

    private suspend fun requestAccessToken(): TokenResponse {
        val authString =
            "${BuildConfig.SPOTIFY_CLIENT_ID}:${BuildConfig.SPOTIFY_CLIENT_SECRET}"
        val authEncoded = Base64.encodeToString(authString.toByteArray(), Base64.NO_WRAP)

        return RetrofitClient.authService.getAccessToken("Basic $authEncoded")
    }
}

