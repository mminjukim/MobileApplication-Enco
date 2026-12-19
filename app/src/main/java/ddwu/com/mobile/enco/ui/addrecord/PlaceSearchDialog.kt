package ddwu.com.mobile.enco.ui.addrecord

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType
import kotlinx.coroutines.CancellationException

@Composable
fun PlaceSearchDialog(
    onDismiss: () -> Unit,
    onSearch: suspend (String) -> List<PlaceSearchResult>,
    onSelected: (PlaceSearchResult) -> Unit
) {
    val query = rememberTextFieldState()
    var requestText by remember { mutableStateOf<String?>(null) }
    var results by remember { mutableStateOf(emptyList<PlaceSearchResult>()) }
    var status by remember { mutableStateOf<String?>(null) }
    var loading by remember { mutableStateOf(false) }

    LaunchedEffect(requestText) {
        val text = requestText ?: return@LaunchedEffect
        try {
            results = onSearch(text)
            if (results.isEmpty()) status = "검색 결과가 없어요. 장소명이나 주소를 확인해 주세요."
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            status = "장소를 검색하지 못했어요. 인터넷 연결과 Places API 설정을 확인해 주세요."
        } finally {
            loading = false
            requestText = null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("장소 검색") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                Column { RecordTextField(query, "장소 이름 또는 주소") }
                if (loading) CircularProgressIndicator()
                status?.let { Text(it, style = EncoType.BodySmall) }
                if (results.isNotEmpty()) {
                    LazyColumn(Modifier.heightIn(max = 280.dp)) {
                        items(results) { place ->
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        onSelected(place)
                                    }
                                    .padding(vertical = EncoSpacing.Space8)
                            ) {
                                Text(place.name, style = EncoType.Body)
                                place.address?.let {
                                    Text(
                                        it,
                                        style = EncoType.BodySmall,
                                        color = EncoColors.TextSecondary
                                    )
                                }
                            }
                            RecordDivider()
                        }
                    }
                    Text("Google Maps", style = EncoType.Label, color = EncoColors.TextPrimary)
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = query.text.isNotBlank() && !loading,
                onClick = {
                    results = emptyList()
                    status = null
                    loading = true
                    requestText = query.text.toString().trim()
                }
            ) { Text("검색") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("취소") } }
    )
}
