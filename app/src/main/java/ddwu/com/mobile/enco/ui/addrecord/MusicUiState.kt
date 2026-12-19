package ddwu.com.mobile.enco.ui.addrecord

import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.MusicApiService.SearchType
import ddwu.com.mobile.enco.network.Track

data class MusicUiState(
    val query: String = "",
    val searchType: SearchType = SearchType.ARTIST,
    val artists: List<Artist> = emptyList(),
    val tracks: List<Track> = emptyList(),
    val loading: Boolean = false,
    val errorMessage: String? = null,
    val searched: Boolean = false,
)