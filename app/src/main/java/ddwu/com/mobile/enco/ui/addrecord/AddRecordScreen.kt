package ddwu.com.mobile.enco.ui.addrecord

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import ddwu.com.mobile.enco.R
import ddwu.com.mobile.enco.data.repository.CameraPhoto
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import ddwu.com.mobile.enco.network.Artist
import ddwu.com.mobile.enco.network.Track
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoTheme
import ddwu.com.mobile.enco.ui.theme.EncoType
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@Composable
fun AddRecordScreen(
    viewModel: AddRecordViewModel,
    modifier: Modifier = Modifier,
    onClose: () -> Unit = {}
) {
    val uiState by viewModel.recordUiState.collectAsStateWithLifecycle()
    val artists by viewModel.selectedArtists.collectAsStateWithLifecycle()
    val tracks by viewModel.selectedTracks.collectAsStateWithLifecycle()
    if (uiState.loading || uiState.loadFailed) {
        Box(modifier.fillMaxSize().background(EncoColors.Background), contentAlignment = Alignment.Center) {
            if (uiState.loading) CircularProgressIndicator(color = EncoColors.Primary)
            else Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("기록을 불러오지 못했습니다.", color = EncoColors.TextSecondary)
                TextButton(onClick = onClose) { Text("닫기") }
            }
        }
        return
    }
    var searchScreen by rememberSaveable { mutableStateOf<String?>(null) }

    val stateHolder = rememberSaveableStateHolder()

    BackHandler(searchScreen != null || uiState.saving) {
        if (!uiState.saving) searchScreen = null
    }
    when (searchScreen) {
        "artist" -> ArtistSearchScreen(modifier, viewModel, onBack = { searchScreen = null })
        "track" -> TrackSearchScreen(viewModel, modifier, onBack = { searchScreen = null })
        else -> stateHolder.SaveableStateProvider("record-form") {
            AddRecordContent(
                uiState = uiState,
                artists = artists,
                tracks = tracks,
                titleState = viewModel.titleState,
                reviewState = viewModel.reviewState,
                onSearchPlaces = viewModel::searchPlaces,
                onCloseClick = onClose,
                onSaveClick = viewModel::saveRecord,
                onDateChange = viewModel::updateDate,
                onImportPhoto = viewModel::importPhoto,
                onCreateCameraPhoto = viewModel::createCameraPhoto,
                onFinishCameraPhoto = viewModel::finishCameraPhoto,
                onVenueChange = viewModel::updateVenue,
                onRatingChange = viewModel::updateRating,
                onArtistSearch = { searchScreen = "artist" },
                onTrackSearch = { searchScreen = "track" },
                modifier = modifier
            )
        }
    }
    LaunchedEffect(uiState.saveCompleted) {
        if (uiState.saveCompleted) onClose()
    }
}

@Composable
private fun AddRecordContent(
    uiState: AddRecordUiState,
    artists: List<Artist>,
    tracks: List<Track>,
    titleState: TextFieldState,
    reviewState: TextFieldState,
    onSearchPlaces: suspend (String) -> List<PlaceSearchResult>,
    onCloseClick: () -> Unit,
    onSaveClick: () -> Unit,
    onDateChange: (String) -> Unit,
    onImportPhoto: suspend (Uri) -> Boolean,
    onCreateCameraPhoto: suspend () -> CameraPhoto,
    onFinishCameraPhoto: suspend (String, Boolean) -> Boolean,
    onVenueChange: (String, String?, Double, Double, String?) -> Unit,
    onRatingChange: (Int) -> Unit,
    onArtistSearch: () -> Unit,
    onTrackSearch: () -> Unit,
    modifier: Modifier = Modifier,
    preview: Boolean = false
) {
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(EncoColors.Background)
            .imePadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    start = EncoSpacing.Space4,
                    end = EncoSpacing.Space16,
                    top = EncoSpacing.Space12,
                    bottom = EncoSpacing.Space8,
                ),
            horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space2, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onCloseClick,
                enabled = !uiState.saving,
            ) {
                Icon(
                    modifier = Modifier.size(
                        width = 10.dp,
                        height = 10.dp
                    ),
                    painter = painterResource(R.drawable.ic_close),
                    contentDescription = "닫기",
                    tint = EncoColors.TextPrimary
                )
            }
            Text(
                modifier = Modifier.weight(1f),
                text = if (uiState.editMode) "기록 수정" else "기록 추가",
                style = EncoType.Title,
                color = EncoColors.TextPrimary,
            )
            Button(
                onClick = onSaveClick,
                enabled = !uiState.saving,
                modifier = Modifier
                    .width(64.dp)
                    .height(36.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = EncoColors.Accent,
                    contentColor = EncoColors.OnAccent
                ),
                shape = RoundedCornerShape(EncoRadius.Sm),
                contentPadding = PaddingValues(horizontal = EncoSpacing.Space8)
            ) {
                Text(
                    text = "저장",
                    style = EncoType.BodyStrong,
                )
            }
        }


        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(EncoSpacing.Space16),
            verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space24)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("공연 제목")
                RecordTextField(titleState, "공연 제목을 입력하세요", error = uiState.titleError)
            }

            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("공연 일시")
                Text(
                    text = uiState.performanceDate.ifBlank { "공연 날짜를 선택하세요" },
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showDatePicker = true },
                    style = EncoType.Body, color = EncoColors.TextPrimary
                )
                RecordDivider()
            }

            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("아티스트")
                if (artists.isEmpty()) {
                    Text(
                        "아티스트 검색", Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onArtistSearch),
                        color = EncoColors.TextSecondary, style = EncoType.Body
                    )
                    RecordDivider()
                } else {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clickable(onClick = onArtistSearch),
                        verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space12)
                    ) {
                        artists.forEach { artist ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12)
                            ) {
                                val image = artist.images?.lastOrNull()?.url
                                Box(
                                    Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(EncoColors.Surface),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (image == null) Text(
                                        artist.name.take(1),
                                        color = EncoColors.TextPrimary
                                    )
                                    else AsyncImage(
                                        image,
                                        null,
                                        Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                }
                                Text(
                                    artist.name,
                                    style = EncoType.Body,
                                    color = EncoColors.TextPrimary
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(EncoSpacing.Space8))
                    Image(
                        painterResource(R.drawable.ic_spotify_logo), "Spotify",
                        Modifier
                            .width(72.dp)
                            .height(20.dp)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("기억에 남았던 곡 ${tracks.size}곡")
                tracks.forEachIndexed { index, track ->
                    key(track.id) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 44.dp)
                                .padding(vertical = EncoSpacing.Space8),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(
                                EncoSpacing.Space12,
                                Alignment.Start
                            ),
                        ) {
                            Text(
                                (index + 1).toString().padStart(2, '0'),
                                style = EncoType.Label,
                                color = EncoColors.TextSecondary
                            )
                            Text(
                                track.name, Modifier.weight(1f),
                                style = EncoType.Body,
                                color = EncoColors.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        RecordDivider()
                    }
                }
                Text(
                    "+ 곡 추가", Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onTrackSearch),
                    color = EncoColors.TextPrimary, style = EncoType.BodySmall
                )
            }

            RecordPhotoSection(
                uiState.imageUri,
                onImportPhoto,
                onCreateCameraPhoto,
                onFinishCameraPhoto
            )
            RecordVenueSection(uiState, onVenueChange, onSearchPlaces, preview)

            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("별점")
                Row(verticalAlignment = Alignment.CenterVertically) {
                    for (star in 1..5) {
                        val filled = star <= uiState.rating
                        Text(
                            text = if (filled) "★" else "☆",
                            modifier = Modifier
                                .clickable {
                                    onRatingChange(if (uiState.rating == star) 0 else star)
                                }
                                .padding(
                                    horizontal = EncoSpacing.Space8,
                                    vertical = EncoSpacing.Space12
                                ),
                            color = if (filled) EncoColors.Accent else EncoColors.TextSecondary,
                            style = EncoType.Headline
                        )
                    }
                    Text(
                        uiState.rating.toString(),
                        color = EncoColors.TextSecondary, style = EncoType.BodyStrong
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
                FieldLabel("감상평")
                RecordTextField(reviewState, "공연의 인상을 적어 보세요", maxLength = 500)
                Text(
                    "${reviewState.text.length}/500", Modifier.align(Alignment.End),
                    style = EncoType.Caption, color = EncoColors.TextSecondary
                )
            }

            uiState.errorMessage?.let {
                Text(it, color = EncoColors.Error, style = EncoType.BodySmall)
            }
        }
    }

    if (showDatePicker) {
        val initial = LocalDate.parse(uiState.performanceDate)
            .atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val picker = rememberDatePickerState(initialSelectedDateMillis = initial)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    picker.selectedDateMillis?.let {
                        onDateChange(
                            Instant.ofEpochMilli(it).atOffset(ZoneOffset.UTC).toLocalDate()
                                .format(DateTimeFormatter.ISO_LOCAL_DATE)
                        )
                    }
                    showDatePicker = false
                }) { Text("확인") }
            },
            dismissButton = { TextButton(onClick = { showDatePicker = false }) { Text("취소") } }
        ) { DatePicker(state = picker) }
    }
}

@Composable
internal fun FieldLabel(label: String) {
    Text(label, style = EncoType.Label, color = EncoColors.TextSecondary)
}

@Composable
internal fun RecordDivider(error: Boolean = false) {
    HorizontalDivider(
        thickness = EncoBorder.Hairline,
        color = if (error) EncoColors.Error else EncoColors.Divider
    )
}

@Composable
internal fun RecordTextField(
    state: TextFieldState,
    placeholder: String,
    error: String? = null,
    maxLength: Int? = null
) {
    BasicTextField(
        state = state,
        lineLimits = if (maxLength == null) TextFieldLineLimits.SingleLine else TextFieldLineLimits.MultiLine(
            1,
            6
        ),
        textStyle = EncoType.Body.copy(color = EncoColors.TextPrimary),
        cursorBrush = SolidColor(EncoColors.Primary),
        inputTransformation = maxLength?.let { InputTransformation.maxLengthReject(it) },
        modifier = Modifier.fillMaxWidth(),
        decorator = { inner ->
            Box(Modifier.padding(vertical = EncoSpacing.Space4)) {
                if (state.text.isEmpty()) {
                    Text(placeholder, style = EncoType.Body, color = EncoColors.TextSecondary)
                }
                inner()
            }
        }
    )
    RecordDivider(error != null)
    error?.let { Text(it, style = EncoType.Caption, color = EncoColors.Error) }
}

@Preview(showSystemUi = true)
@Composable
private fun Preview() {
    EncoTheme {
        Scaffold { padding ->
            AddRecordContent(
                uiState = AddRecordUiState(performanceDate = "2026-12-02"),
                artists = emptyList(),
                tracks = emptyList(),
                titleState = rememberTextFieldState(),
                reviewState = rememberTextFieldState(),
                onSearchPlaces = { emptyList() },
                onCloseClick = {},
                onSaveClick = {},
                onDateChange = {},
                onImportPhoto = { false },
                onCreateCameraPhoto = { error("미리보기에서는 카메라를 사용할 수 없습니다.") },
                onFinishCameraPhoto = { _, _ -> false },
                onVenueChange = { _, _, _, _, _ -> },
                onRatingChange = {},
                onArtistSearch = {},
                onTrackSearch = {},
                modifier = Modifier.padding(padding),
                preview = true
            )
        }
    }
}
