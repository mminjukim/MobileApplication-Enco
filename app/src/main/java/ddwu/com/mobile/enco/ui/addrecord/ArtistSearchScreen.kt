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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.SpotifyImage
import ddwu.com.mobile.enco.ui.components.EncoButton
import ddwu.com.mobile.enco.ui.components.SearchBar
import ddwu.com.mobile.enco.ui.components.TopBar
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoTheme
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun ArtistSearchScreen(
    modifier: Modifier = Modifier,
    viewModel: AddRecordViewModel,
    onBack: () -> Unit = {},
) {
    val uiState by viewModel.artistSearchUiState.collectAsStateWithLifecycle()
    val selectedArtists by viewModel.selectedArtists.collectAsStateWithLifecycle()

    ArtistSearchContent(
        modifier = modifier,
        uiState = uiState,
        onSearch = viewModel::searchArtists,
        selectedArtists = selectedArtists,
        onToggleArtist = viewModel::toggleArtist,
        onBack = onBack,
    )
}

@Composable
fun ArtistSearchContent(
    modifier: Modifier = Modifier,
    onSearch: (String) -> Unit,
    uiState: MusicUiState,
    selectedArtists: List<Artist>,
    onToggleArtist: (Artist) -> Unit,
    onBack: () -> Unit = {},
) {
    val searchState = rememberTextFieldState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoColors.Background)
    ) {
        TopBar(
            "아티스트 검색",
            onBack
        )
        SearchBar(
            state = searchState,
            onSearch = { onSearch(searchState.text.toString()) },
            placeholder = "아티스트 이름을 입력하세요",
            enabled = !uiState.loading,
        )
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

                uiState.artists.isEmpty() -> {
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
                            items = uiState.artists,
                            key = { it.id }
                        ) { artist ->
                            ArtistItem(
                                artist = artist,
                                selected = selectedArtists.any { it.id == artist.id },
                                onSelectedChange = { onToggleArtist(artist) },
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
                    text = "완료 (${selectedArtists.size})",
                    onClick = onBack,
                    enabled = selectedArtists.isNotEmpty(),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ArtistItem(
    artist: Artist,
    selected: Boolean,
    onSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val uriHandler = LocalUriHandler.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .toggleable(selected, role = Role.Checkbox, onValueChange = onSelectedChange),
        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArtistAvatar(artist)
        Text(
            text = artist.name,
            modifier = Modifier.weight(1f),
            style = EncoType.Body,
            color = EncoColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = "Spotify에서 열기",
            style = EncoType.Caption,
            color = EncoColors.TextSecondary,
            modifier = Modifier
                .clickable {
                    uriHandler.openUri("https://open.spotify.com/artist/${Uri.encode(artist.id)}")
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

@Composable
private fun ArtistAvatar(artist: Artist) {
    val url = artist.images?.lastOrNull { it.url.startsWith("https://") }?.url
    var loadFailed by remember(url) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(EncoColors.Surface),
        contentAlignment = Alignment.Center
    ) {
        if (url != null && !loadFailed) {
            AsyncImage(
                model = url,
                contentDescription = "${artist.name} 프로필 이미지",
                modifier = Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true }
            )
        } else {
            Text(
                text = artist.name.trim().take(1).uppercase(),
                style = EncoType.BodyStrong,
                color = EncoColors.TextPrimary
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun Preview() {
    EncoTheme {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            ArtistSearchContent(
                modifier = Modifier.padding(innerPadding),
                uiState = MusicUiState(
                    searched = true,
                    artists = listOf(
                        Artist("1", "Jaco Pastorius", null),
                        Artist(
                            "2",
                            "아이유",
                            listOf(SpotifyImage("https://i.scdn.co/image/ab6761610000f178617ede1145fa0b7d1076129a"))
                        )
                    )
                ),
                onSearch = {},
                selectedArtists = emptyList(),
                onToggleArtist = {}
            )
        }
    }
}