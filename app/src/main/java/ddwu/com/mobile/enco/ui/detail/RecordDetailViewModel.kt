package ddwu.com.mobile.enco.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import ddwu.com.mobile.enco.data.RecordWithDetails
import ddwu.com.mobile.enco.data.repository.RecordRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface RecordDetailState {
    data object Loading : RecordDetailState
    data object Missing : RecordDetailState
    data object Error : RecordDetailState
    data class Ready(val details: RecordWithDetails) : RecordDetailState
}

enum class RecordDeletionState { Idle, Deleting, Deleted, Failed }

class RecordDetailViewModel(
    private val recordId: Int,
    private val repository: RecordRepository
) : ViewModel() {

    private val _state = MutableStateFlow<RecordDetailState>(RecordDetailState.Loading)
    val state = _state.asStateFlow()

    private val _deletion = MutableStateFlow(RecordDeletionState.Idle)
    val deletion = _deletion.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                repository.observeRecord(recordId).collect { details ->
                    _state.value = if (details == null) {
                        RecordDetailState.Missing
                    } else {
                        RecordDetailState.Ready(details)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _state.value = RecordDetailState.Error
            }
        }
    }

    fun deleteRecord() {
        if (_deletion.value == RecordDeletionState.Deleting ||
            _deletion.value == RecordDeletionState.Deleted
        ) return

        _deletion.value = RecordDeletionState.Deleting
        viewModelScope.launch {
            try {
                repository.deleteRecord(recordId)
                _deletion.value = RecordDeletionState.Deleted
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _deletion.value = RecordDeletionState.Failed
            }
        }
    }

    fun dismissDeleteError() {
        if (_deletion.value == RecordDeletionState.Failed) {
            _deletion.value = RecordDeletionState.Idle
        }
    }
}
