package ddwu.com.mobile.enco.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    private const val AUTH_URL = "https://accounts.spotify.com/"
    private const val SEARCH_URL = "https://api.spotify.com/"

    val authService: MusicApiService by lazy {
        createService(AUTH_URL)
    }

    val searchService: MusicApiService by lazy {
        createService(SEARCH_URL)
    }

    private fun createService(baseUrl: String): MusicApiService {
        return Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MusicApiService::class.java)
    }
}