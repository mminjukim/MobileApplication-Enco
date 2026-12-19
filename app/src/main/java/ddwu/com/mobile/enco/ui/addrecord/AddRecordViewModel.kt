package ddwu.com.mobile.enco.ui.addrecord

import android.net.Uri
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordTrack
import ddwu.com.mobile.enco.data.repository.MusicRepository
import ddwu.com.mobile.enco.data.repository.PlaceRepository
import ddwu.com.mobile.enco.data.repository.RecordPhotoRepository
import ddwu.com.mobile.enco.data.repository.RecordRepository
import ddwu.com.mobile.enco.network.Album
import ddwu.com.mobile.enco.network.ApiResult
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.MusicApiService.SearchType
import ddwu.com.mobile.enco.network.SpotifyImage
import ddwu.com.mobile.enco.network.Track
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException
import java.time.LocalDate

class AddRecordViewModel(
    private val recordRepository: RecordRepository,
    private val musicRepository: MusicRepository,
    private val placeRepository: PlaceRepository,
    private val photoRepository: RecordPhotoRepository,
    recordId: Int? = null,
) : ViewModel() {

    val titleState = TextFieldState()
    val reviewState = TextFieldState()

    private val _artistSearchUiState = MutableStateFlow(
        MusicUiState(searchType = SearchType.ARTIST)
    )
    val artistSearchUiState: StateFlow<MusicUiState> = _artistSearchUiState.asStateFlow()

    private val _trackSearchUiState = MutableStateFlow(
        MusicUiState(searchType = SearchType.TRACK)
    )
    val trackSearchUiState: StateFlow<MusicUiState> = _trackSearchUiState.asStateFlow()

    private val _recordUiState =
        MutableStateFlow(
            AddRecordUiState(
                recordId = recordId,
                performanceDate = LocalDate.now().toString(),
                loading = recordId != null
            )
        )
    val recordUiState = _recordUiState.asStateFlow()

    private val _selectedArtists = MutableStateFlow<List<Artist>>(emptyList())
    val selectedArtists: StateFlow<List<Artist>> = _selectedArtists.asStateFlow()

    private val _selectedTracks = MutableStateFlow<List<Track>>(emptyList())
    val selectedTracks: StateFlow<List<Track>> = _selectedTracks.asStateFlow()

    init {
        if (recordId != null) viewModelScope.launch { loadRecord(recordId) }
        viewModelScope.launch {
            snapshotFlow { titleState.text.toString() }.drop(1).collect {
                _recordUiState.update { it.copy(titleError = null) }
            }
        }
    }

    private suspend fun loadRecord(recordId: Int) {
        val details = try {
            recordRepository.observeRecord(recordId).first()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        if (details == null) {
            _recordUiState.update { it.copy(loading = false, loadFailed = true) }
            return
        }

        val record = details.record
        titleState.edit { replace(0, length, record.title) }
        reviewState.edit { replace(0, length, record.review) }
        _selectedArtists.value = details.artists.sortedBy { it.position }.map { savedArtist ->
            val imageUrl = savedArtist.imageUrl
            val images = if (imageUrl != null) listOf(SpotifyImage(imageUrl)) else null
            Artist(savedArtist.artistId, savedArtist.artistName, images)
        }
        _selectedTracks.value = details.tracks.sortedBy { it.position }.map { savedTrack ->
            val imageUrl = savedTrack.imageUrl
            val albumImages = if (imageUrl != null) listOf(SpotifyImage(imageUrl)) else emptyList()
            // The saved track has artist display names but no artist IDs.
            val artistCredit = Artist(id = "", name = savedTrack.artistName, images = null)
            Track(
                id = savedTrack.trackId,
                name = savedTrack.trackName,
                artists = listOf(artistCredit),
                album = Album(albumImages)
            )
        }
        _recordUiState.update {
            it.copy(
                performanceDate = record.performanceDate,
                imageUri = record.imageUri,
                venueName = record.venueName.orEmpty(),
                address = record.address,
                latitude = record.latitude,
                longitude = record.longitude,
                placeId = record.placeId,
                rating = record.rating,
                loading = false
            )
        }

        val placeId = record.placeId
        if (placeId != null && record.latitude == null) {
            loadSavedVenue(placeId)
        }
    }

    private suspend fun loadSavedVenue(placeId: String) {
        val place = try {
            placeRepository.getPlace(placeId)
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        } ?: return

        val current = _recordUiState.value
        val stillNeedsSavedVenue = current.placeId == place.id && current.latitude == null
        if (stillNeedsSavedVenue) {
            updateVenue(place.name, place.address, place.latitude, place.longitude, place.id)
        }
    }

    suspend fun searchPlaces(query: String) = placeRepository.search(query)

    fun updateDate(date: String) = _recordUiState.update { it.copy(performanceDate = date) }

    suspend fun importPhoto(source: Uri): Boolean {
        val photo = try {
            photoRepository.importPhoto(source)
        } catch (_: IOException) {
            return false
        } catch (_: SecurityException) {
            return false
        }
        _recordUiState.update { it.copy(imageUri = photo) }
        return true
    }

    suspend fun createCameraPhoto() = photoRepository.createCameraPhoto()

    suspend fun finishCameraPhoto(fileName: String, captured: Boolean): Boolean {
        val photo = photoRepository.finishCameraPhoto(fileName, captured) ?: return false
        _recordUiState.update { it.copy(imageUri = photo) }
        return true
    }

    fun updateVenue(
        name: String,
        address: String?,
        latitude: Double,
        longitude: Double,
        placeId: String?
    ) =
        _recordUiState.update {
            it.copy(
                venueName = name,
                address = address,
                latitude = latitude,
                longitude = longitude,
                placeId = placeId
            )
        }

    fun updateRating(rating: Int) =
        _recordUiState.update { it.copy(rating = rating.coerceIn(0, 5)) }

    fun saveRecord() {
        val current = _recordUiState.value
        if (current.loading || current.loadFailed || current.saving || current.saveCompleted) return
        val title = titleState.text.toString().trim()
        if (title.isBlank()) {
            _recordUiState.update { it.copy(titleError = "공연 제목을 입력해 주세요") }
            return
        }

        _recordUiState.update { it.copy(saving = true, errorMessage = null) }
        val review = reviewState.text.toString()
        val draft = _recordUiState.value
        val hasPlaceId = draft.placeId != null
        val artists = _selectedArtists.value
        val tracks = _selectedTracks.value
        viewModelScope.launch {
            try {
                val id = recordRepository.addRecord(
                    record = Record(
                        id = draft.recordId ?: 0,
                        title = title,
                        performanceDate = draft.performanceDate,
                        imageUri = draft.imageUri,
                        venueName = if (hasPlaceId) null else draft.venueName.ifBlank { null },
                        address = if (hasPlaceId) null else draft.address,
                        latitude = if (hasPlaceId) null else draft.latitude,
                        longitude = if (hasPlaceId) null else draft.longitude,
                        placeId = draft.placeId,
                        rating = draft.rating,
                        review = review
                    ),
                    artists = artists,
                    tracks = tracks,
                    editExisting = draft.editMode
                )
                _recordUiState.update {
                    it.copy(recordId = id, saving = false, saveCompleted = true)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _recordUiState.update {
                    it.copy(saving = false, errorMessage = "기록을 저장하지 못했습니다. 다시 시도해 주세요.")
                }
            }
        }
    }

    fun searchArtists(query: String) {
        val keyword = prepareSearch(query, _artistSearchUiState) ?: return
        viewModelScope.launch {
            when (val result = musicRepository.searchArtists(keyword)) {
                is ApiResult.Success -> {
                    _artistSearchUiState.update { state ->
                        state.copy(
                            artists = result.data,
                            loading = false,
                            searched = true
                        )
                    }
                }

                is ApiResult.Error -> handleSearchError(result, _artistSearchUiState)
            }
        }
    }

    fun toggleArtist(artist: Artist) {
        _selectedArtists.update { current ->
            val isSelected = current.any { it.id == artist.id }
            val newList = if (isSelected) {
                current.filterNot { it.id == artist.id }
            } else {
                current + artist
            }
            newList
        }
    }

    fun searchTracks(query: String) {
        val keyword = prepareSearch(query, _trackSearchUiState) ?: return
        viewModelScope.launch {
            when (val result = musicRepository.searchTracks(keyword)) {
                is ApiResult.Success -> {
                    _trackSearchUiState.update { state ->
                        state.copy(
                            tracks = result.data,
                            loading = false,
                            searched = true
                        )
                    }
                }

                is ApiResult.Error -> handleSearchError(result, _trackSearchUiState)
            }
        }
    }

    fun toggleTrack(track: Track): TrackSelectionResult {
        while (true) {
            val current = _selectedTracks.value
            val isAlreadySelected = current.any { it.id == track.id }
            if (!isAlreadySelected && current.size >= RecordTrack.MAX_TRACKS) {
                return TrackSelectionResult.LIMIT_REACHED
            }
            val next = if (isAlreadySelected) {
                current.filterNot { it.id == track.id }
            } else {
                current + track
            }
            if (_selectedTracks.compareAndSet(current, next)) {
                return TrackSelectionResult.CHANGED
            }
        }
    }

    private fun prepareSearch(query: String, uiState: MutableStateFlow<MusicUiState>): String? {
        // 공백 삭제
        val keyword = query.trim()
        if (keyword.isBlank()) {
            uiState.update { state ->
                MusicUiState(searchType = state.searchType)
            }
            return null
        }
        // 검색 시작 시 상태
        uiState.value = MusicUiState(
            query = keyword,
            searchType = uiState.value.searchType,
            loading = true
        )
        return keyword
    }

    private fun handleSearchError(error: ApiResult.Error, uiState: MutableStateFlow<MusicUiState>) {
        val message = when (error) {
            ApiResult.NetworkError -> "인터넷 연결을 확인해주세요."
            is ApiResult.HttpError -> "검색에 실패했습니다."
            is ApiResult.UnexpectedError -> "예상치 못한 오류가 발생했습니다. 다시 시도해 주세요."
        }
        // 검색 완료했으나 오류 발생 시 상태
        uiState.update { state ->
            state.copy(
                loading = false,
                searched = true,
                errorMessage = message
            )
        }
    }
}


enum class TrackSelectionResult {
    CHANGED,
    LIMIT_REACHED,
}
