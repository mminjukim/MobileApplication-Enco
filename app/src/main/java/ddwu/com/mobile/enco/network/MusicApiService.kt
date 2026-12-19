package ddwu.com.mobile.enco.network

import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Query

interface MusicApiService {

    @FormUrlEncoded
    @POST("api/token")
    suspend fun getAccessToken(
        @Header("Authorization") auth: String,
        @Field("grant_type") grantType: String = "client_credentials",
    ): TokenResponse

    @GET("v1/search")
    suspend fun search(
        @Header("Authorization") auth: String,
        @Query("q") query: String,
        @Query("type") type: String,
        @Query("market") market: String = "KR",
        @Query("locale") locale: String = "ko-KR,ko",
        @Query("limit") limit: Int = 10,
    ): SearchResponse

    enum class SearchType(val value: String) {
        ARTIST("artist"),
        TRACK("track"),
    }
}