package ddwu.com.mobile.enco.network

import com.google.gson.annotations.SerializedName

data class TokenResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    @SerializedName("expires_in")
    val expiresIn: Long,
)

data class SearchResponse(
    val artists: ArtistResponse?,
    val tracks: TrackResponse?,
)

data class ArtistResponse(
    val items: List<Artist>,
)

data class TrackResponse(
    val items: List<Track>,
)

data class Artist(
    val id: String,
    val name: String,
    val images: List<SpotifyImage>?,
)

data class Track(
    val id: String,
    val name: String,
    val artists: List<Artist>,
    val album: Album,
)

data class SpotifyImage(
    val url: String,
)

data class Album(
    val images: List<SpotifyImage>,
)