package ddwu.com.mobile.enco.ui.addrecord

data class AddRecordUiState(
    val recordId: Int? = null,
    val performanceDate: String = "",
    val imageUri: String? = null,
    val venueName: String = "",
    val address: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val rating: Int = 0,
    val titleError: String? = null,
    val errorMessage: String? = null,
    val saving: Boolean = false,
    val saveCompleted: Boolean = false,
    val placeId: String? = null,
    val loading: Boolean = false,
    val loadFailed: Boolean = false,
) {
    val editMode: Boolean
        get() = recordId != null
}