package ddwu.com.mobile.enco.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ddwu.com.mobile.enco.data.RecordWithArtists
import ddwu.com.mobile.enco.data.repository.RecordRepository
import ddwu.com.mobile.enco.ui.map.RecordedVenue
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecordItemUiState(
    val id: Int,
    val title: String,
    val artists: String,
    val venueAndDate: String,
    val review: String,
    val imageUri: String? = null,
)

sealed interface RecordListUiState {
    data object Loading : RecordListUiState
    data object Error : RecordListUiState
    data class Ready(
        val records: List<RecordItemUiState>,
        val venues: List<RecordedVenue> = emptyList()
    ) : RecordListUiState
}

class RecordViewModel(private val repository: RecordRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<RecordListUiState>(RecordListUiState.Loading)
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.observeRecords().collect { entries ->
                    val items = entries.map { entry -> toRecordItem(entry) }
                    val venues = entries.mapNotNull { RecordedVenue.fromRecord(it.record) }
                    _uiState.value = RecordListUiState.Ready(items, venues)
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.value = RecordListUiState.Error
            }
        }
    }

    private fun toRecordItem(entry: RecordWithArtists): RecordItemUiState {
        val record = entry.record
        val artistNames = entry.artists.sortedBy { it.position }
            .joinToString(", ") { it.artistName }
        val date = record.performanceDate.replace('-', '.')
        val venue = record.venueName.orEmpty()
        val venueAndDate = if (venue.isBlank()) date else "$venue $date"

        return RecordItemUiState(
            id = record.id,
            title = record.title,
            artists = artistNames,
            venueAndDate = venueAndDate,
            review = record.review,
            imageUri = record.imageUri
        )
    }
}
