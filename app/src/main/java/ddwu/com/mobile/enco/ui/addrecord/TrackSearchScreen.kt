package ddwu.com.mobile.enco.ui.addrecord

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import ddwu.com.mobile.enco.data.entity.RecordTrack
import ddwu.com.mobile.enco.network.Album
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.SpotifyImage
import ddwu.com.mobile.enco.network.Track
import ddwu.com.mobile.enco.ui.components.EncoButton
import ddwu.com.mobile.enco.ui.components.SearchBar
import ddwu.com.mobile.enco.ui.components.TopBar
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoTheme
import ddwu.com.mobile.enco.ui.theme.EncoType
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@Composable
fun TrackSearchScreen(
    viewModel: AddRecordViewModel,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val uiState by viewModel.trackSearchUiState.collectAsStateWithLifecycle()
    val selectedTracks by viewModel.selectedTracks.collectAsStateWithLifecycle()

    TrackSearchContent(
        uiState = uiState,
        selectedTracks = selectedTracks,
        onSearch = viewModel::searchTracks,
        onToggleTrack = viewModel::toggleTrack,
        modifier = modifier,
        onBack = onBack,
    )
}

@Composable
fun TrackSearchContent(
    uiState: MusicUiState,
    selectedTracks: List<Track>,
    onSearch: (String) -> Unit,
    onToggleTrack: (Track) -> TrackSelectionResult,
    modifier: Modifier = Modifier,
    onBack: () -> Unit = {},
) {
    val searchState = rememberTextFieldState()
    var showLimitMessage by remember {
        mutableStateOf(false)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoColors.Background)
    ) {
        TopBar(
            "곡 검색",
            onBack
        )
        SearchBar(
            state = searchState,
            onSearch = { onSearch(searchState.text.toString()) },
            placeholder = "곡 제목을 입력하세요",
            enabled = !uiState.loading,
        )
        if (showLimitMessage) {
            Text(
                text = "최대 ${RecordTrack.MAX_TRACKS}곡까지 추가할 수 있어요",
                style = EncoType.BodySmall,
                color = EncoColors.TextSecondary,
                modifier = Modifier.padding(
                    horizontal = EncoSpacing.Space16,
                    vertical = EncoSpacing.Space8
                )
            )
        }
        LaunchedEffect(showLimitMessage) {
            if (showLimitMessage) {
                delay(2000L.milliseconds)
                showLimitMessage = false
            }
        }
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentAlignment = Alignment.Center,
        ) {
            when {
                uiState.loading -> {
                    CircularProgressIndicator(
                        color = EncoColors.Primary
                    )
                }

                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage,
                        style = EncoType.BodySmall,
                        color = EncoColors.Error,
                    )
                }

                !uiState.searched -> {
                    Text(
                        text = "검색어를 입력한 뒤 검색 버튼을 눌러 주세요",
                        style = EncoType.BodySmall,
                        color = EncoColors.TextSecondary,
                    )
                }

                uiState.tracks.isEmpty() -> {
                    Text(
                        text = "검색 결과가 없습니다",
                        style = EncoType.BodySmall,
                        color = EncoColors.TextSecondary,
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(
                            items = uiState.tracks,
                            key = { it.id }
                        ) { track ->
                            TrackItem(
                                track = track,
                                selected = selectedTracks.any { it.id == track.id },
                                onSelectedChange = {
                                    showLimitMessage = onToggleTrack(track) == TrackSelectionResult.LIMIT_REACHED
                                },
                                modifier = Modifier.padding(horizontal = EncoSpacing.Space16)
                            )
                        }
                    }
                }
            }
        }
        Column {
            HorizontalDivider(
                thickness = EncoBorder.Hairline,
                color = EncoColors.Divider
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(EncoSpacing.Space16)
            ) {
                EncoButton(
                    text = "완료 (${selectedTracks.size}곡)",
                    onClick = onBack,
                    enabled = selectedTracks.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun TrackItem(
    track: Track,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    val url = track.album.images.lastOrNull { it.url.startsWith("https://") }?.url
    var loadFailed by remember(url) { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp)
            .toggleable(selected, role = Role.Checkbox, onValueChange = onSelectedChange),
        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(EncoRadius.Md))
                .background(color = EncoColors.Surface)
        ) {
            if (url != null && !loadFailed) {
                AsyncImage(
                    model = url,
                    contentDescription = "${track.name} 앨범 이미지",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    onError = { loadFailed = true }
                )
            }
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space4, Alignment.Top),
            horizontalAlignment = Alignment.Start,
        ) {
            Text(
                text = track.name,
                style = EncoType.Body,
                color = if (selected) {
                    EncoColors.TextHighlight
                } else {
                    EncoColors.TextPrimary
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = track.artists.joinToString(", ") { it.name },
                style = EncoType.BodySmall,
                color = EncoColors.TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = "Spotify에서 열기",
            style = EncoType.Caption,
            color = EncoColors.TextSecondary,
            modifier = Modifier
                .clickable {
                    uriHandler.openUri("https://open.spotify.com/track/${Uri.encode(track.id)}")
                }
                .padding(vertical = EncoSpacing.Space16)
        )
        Checkbox(
            checked = selected,
            onCheckedChange = null,
            modifier = Modifier.size(20.dp),
            colors = CheckboxDefaults.colors(
                checkedColor = EncoColors.Primary,
                uncheckedColor = EncoColors.TextSecondary,
                checkmarkColor = EncoColors.OnPrimary
            )
        )
    }
}