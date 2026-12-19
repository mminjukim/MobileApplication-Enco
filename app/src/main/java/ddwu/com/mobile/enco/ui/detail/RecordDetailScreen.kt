package ddwu.com.mobile.enco.ui.detail

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.google.android.gms.maps.model.LatLng
import ddwu.com.mobile.enco.R
import ddwu.com.mobile.enco.data.RecordWithDetails
import ddwu.com.mobile.enco.data.entity.Record
import ddwu.com.mobile.enco.data.entity.RecordTrack
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import ddwu.com.mobile.enco.ui.components.BackButton
import ddwu.com.mobile.enco.ui.components.RecordVenueMap
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType
import kotlinx.coroutines.CancellationException

@Composable
fun RecordDetailScreen(
    viewModel: RecordDetailViewModel,
    getPlace: suspend (String) -> PlaceSearchResult?,
    onClose: () -> Unit,
    onEdit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val deletion by viewModel.deletion.collectAsStateWithLifecycle()
    val deleting = deletion == RecordDeletionState.Deleting || deletion == RecordDeletionState.Deleted
    var confirmDelete by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(deletion) {
        if (deletion == RecordDeletionState.Deleted) onClose()
    }
    BackHandler(enabled = deleting) {}

    Column(modifier.fillMaxSize().background(EncoColors.Background)) {
        Row(
            modifier = Modifier.fillMaxWidth().height(56.dp).padding(end = EncoSpacing.Space8),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BackButton(onClick = { if (!deleting) onClose() })
            if (state is RecordDetailState.Ready) {
                TextButton(onClick = onEdit, enabled = !deleting) {
                    Text("수정", style = EncoType.BodyStrong, color = EncoColors.Primary)
                }
            }
        }

        when (val current = state) {
            is RecordDetailState.Ready -> RecordDetailContent(
                details = current.details,
                getPlace = getPlace,
                onDelete = { confirmDelete = true },
                deleting = deleting,
                modifier = Modifier.weight(1f)
            )
            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (current) {
                    RecordDetailState.Loading -> CircularProgressIndicator(color = EncoColors.Primary)
                    RecordDetailState.Missing -> Text("기록을 찾을 수 없습니다.", color = EncoColors.TextSecondary)
                    RecordDetailState.Error -> Text("기록을 불러오지 못했습니다.", color = EncoColors.TextSecondary)
                }
            }
        }
    }

    if (confirmDelete && state is RecordDetailState.Ready) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("기록을 삭제할까요?") },
            text = { Text("삭제한 기록은 복구할 수 없습니다.") },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) { Text("취소") }
            },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    viewModel.deleteRecord()
                }) {
                    Text("삭제", color = EncoColors.Error)
                }
            }
        )
    }

    if (deletion == RecordDeletionState.Failed) {
        AlertDialog(
            onDismissRequest = viewModel::dismissDeleteError,
            text = { Text("기록을 삭제하지 못했습니다. 다시 시도해 주세요.") },
            confirmButton = {
                TextButton(onClick = viewModel::dismissDeleteError) { Text("확인") }
            }
        )
    }
}

@Composable
internal fun RecordDetailContent(
    details: RecordWithDetails,
    getPlace: suspend (String) -> PlaceSearchResult?,
    onDelete: () -> Unit,
    deleting: Boolean,
    modifier: Modifier = Modifier
) {
    val record = details.record
    Column(
        modifier = modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(EncoSpacing.Space16),
        verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space24)
    ) {
        if (!record.imageUri.isNullOrBlank()) {
            AsyncImage(
                model = record.imageUri,
                contentDescription = "대표 사진",
                modifier = Modifier.fillMaxWidth().height(200.dp).background(EncoColors.Surface),
                contentScale = ContentScale.Crop
            )
        }
        Text(record.title, style = EncoType.Headline, color = EncoColors.TextPrimary)

        DetailSection("공연 일시") {
            Text(record.performanceDate.replace('-', '.'), style = EncoType.Body, color = EncoColors.TextPrimary)
        }
        if (details.artists.isNotEmpty()) {
            DetailSection("아티스트") {
                details.artists.sortedBy { it.position }.forEach { artist ->
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(EncoColors.Surface),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(artist.artistName.take(1), style = EncoType.BodyStrong, color = EncoColors.TextPrimary)
                            if (!artist.imageUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = artist.imageUrl,
                                    contentDescription = null,
                                    modifier = Modifier.fillMaxSize(),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }
                        Text(artist.artistName, style = EncoType.Body, color = EncoColors.TextPrimary)
                    }
                }
            }
        }
        if (details.tracks.isNotEmpty()) {
            DetailSection("기억에 남았던 곡 ${details.tracks.size}곡") {
                details.tracks.sortedBy { it.position }.forEach { track ->
                    TrackRow(track)
                    HorizontalDivider(color = EncoColors.Divider)
                }
                Image(
                    painter = painterResource(R.drawable.ic_spotify_logo),
                    contentDescription = "Spotify",
                    modifier = Modifier.padding(horizontal = EncoSpacing.Space4, vertical = EncoSpacing.Space12)
                        .size(width = 73.dp, height = 20.dp)
                )
            }
        }

        val hasVenueDetails = record.placeId != null || !record.venueName.isNullOrBlank() ||
            !record.address.isNullOrBlank() || (record.latitude != null && record.longitude != null)
        if (hasVenueDetails) {
            key(record.placeId) { VenueDetails(record, getPlace) }
        }
        DetailSection("별점") {
            Row(
                horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space4)) {
                    for (star in 1..5) {
                        val filled = star <= record.rating
                        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
                            Text(
                                if (filled) "★" else "☆",
                                style = EncoType.Headline,
                                color = if (filled) EncoColors.Accent else EncoColors.TextSecondary
                            )
                        }
                    }
                }
                Text(record.rating.toString(), style = EncoType.BodyStrong, color = EncoColors.TextSecondary)
            }
        }
        if (record.review.isNotBlank()) {
            DetailSection("감상평") {
                Text(record.review, style = EncoType.Body, color = EncoColors.TextPrimary)
            }
        }
        TextButton(onClick = onDelete, enabled = !deleting, modifier = Modifier.fillMaxWidth()) {
            Text(
                if (deleting) "삭제 중" else "삭제",
                style = EncoType.BodyStrong,
                color = EncoColors.Error
            )
        }
    }
}

@Composable
private fun DetailSection(label: String, content: @Composable () -> Unit) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
        Text(label, style = EncoType.Label, color = EncoColors.TextSecondary)
        content()
    }
}

@Composable
private fun TrackRow(track: RecordTrack) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 64.dp),
        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        AsyncImage(
            model = track.imageUrl,
            contentDescription = null,
            modifier = Modifier.size(40.dp).clip(RoundedCornerShape(EncoRadius.Md)).background(EncoColors.Surface),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space2)
        ) {
            Text(track.trackName, maxLines = 2, overflow = TextOverflow.Ellipsis, style = EncoType.Body, color = EncoColors.TextPrimary)
            Text(track.artistName, maxLines = 2, overflow = TextOverflow.Ellipsis, style = EncoType.BodySmall, color = EncoColors.TextSecondary)
        }
        TextButton(onClick = {
            uriHandler.openUri("https://open.spotify.com/track/${Uri.encode(track.trackId)}")
        }) {
            Text("Spotify에서 열기", style = EncoType.Caption, color = EncoColors.TextSecondary)
        }
    }
}

@Composable
private fun VenueDetails(record: Record, getPlace: suspend (String) -> PlaceSearchResult?) {
    val hasCoordinates = record.latitude != null && record.longitude != null
    val placeId = record.placeId
    val needsPlaceLookup = !hasCoordinates && placeId != null
    var place by remember(placeId, needsPlaceLookup) { mutableStateOf<PlaceSearchResult?>(null) }
    LaunchedEffect(placeId, needsPlaceLookup) {
        if (needsPlaceLookup) {
            place = try {
                getPlace(placeId)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                null
            }
        }
    }
    val venue = place?.name ?: record.venueName.orEmpty()
    val address = place?.address ?: record.address
    val latitude = place?.latitude ?: record.latitude
    val longitude = place?.longitude ?: record.longitude
    DetailSection("장소") {
        if (venue.isNotBlank()) Text(venue, style = EncoType.BodyStrong, color = EncoColors.TextPrimary)
        if (!address.isNullOrBlank()) Text(address, style = EncoType.BodySmall, color = EncoColors.TextSecondary)
        if (latitude != null && longitude != null) {
            RecordVenueMap(LatLng(latitude, longitude), venue)
        }
    }
}
