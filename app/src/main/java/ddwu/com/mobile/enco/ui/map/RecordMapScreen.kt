package ddwu.com.mobile.enco.ui.map

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.MapStyleOptions
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import ddwu.com.mobile.enco.R
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import ddwu.com.mobile.enco.ui.components.RecordMarkerAnchor
import ddwu.com.mobile.enco.ui.components.rememberRecordMarkerIcon
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType

@OptIn(MapsComposeExperimentalApi::class)
@Composable
internal fun RecordMapScreen(
    recordedVenues: List<RecordedVenue>,
    getPlace: suspend (String) -> PlaceSearchResult?,
    modifier: Modifier = Modifier
) {
    var venues by remember(recordedVenues) {
        mutableStateOf<List<MapVenue>?>(if (recordedVenues.isEmpty()) emptyList() else null)
    }
    LaunchedEffect(recordedVenues) {
        if (recordedVenues.isNotEmpty()) venues = resolveMapVenues(recordedVenues, getPlace)
    }
    val isLoadingVenues = venues == null
    val mapVenues = venues.orEmpty()
    val hasRecordedVenues = recordedVenues.isNotEmpty()

    var selectedKey by remember { mutableStateOf<String?>(null) }
    val selectedVenue = mapVenues.firstOrNull { it.key == selectedKey }
    BackHandler(enabled = selectedVenue != null) { selectedKey = null }

    val camera = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(LatLng(37.5665, 126.9780), 12f)
    }
    val resources = LocalResources.current
    val style = remember(resources) {
        resources.openRawResource(R.raw.record_map_style).bufferedReader().use {
            MapStyleOptions(it.readText())
        }
    }
    var mapSize by remember { mutableStateOf(IntSize.Zero) }
    var mapReady by remember { mutableStateOf(false) }
    val points = mapVenues.map { it.coordinate }.distinct()
    val cameraPaddingPx = with(LocalDensity.current) { 56.dp.roundToPx() }
    LaunchedEffect(points, mapSize, mapReady, cameraPaddingPx) {
        if (!mapReady) return@LaunchedEffect
        val hasOnePoint = points.size == 1
        val canFitMarkers = minOf(mapSize.width, mapSize.height) > cameraPaddingPx * 2
        when {
            hasOnePoint -> camera.move(CameraUpdateFactory.newLatLngZoom(points.first(), 15f))
            points.size > 1 && canFitMarkers -> {
                val bounds = LatLngBounds.builder()
                for (point in points) {
                    bounds.include(point)
                }
                camera.move(
                    CameraUpdateFactory.newLatLngBounds(
                        bounds.build(), mapSize.width, mapSize.height, cameraPaddingPx
                    )
                )
            }
        }
    }

    var cardHeight by remember { mutableIntStateOf(0) }
    val cardSpace = if (selectedVenue != null) {
        with(LocalDensity.current) { cardHeight.toDp() } + EncoSpacing.Space16
    } else 0.dp

    Box(
        modifier
            .fillMaxSize()
            .background(EncoColors.Background)
    ) {
        GoogleMap(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { mapSize = it },
            cameraPositionState = camera,
            properties = MapProperties(mapStyleOptions = style),
            uiSettings = MapUiSettings(
                mapToolbarEnabled = false,
                zoomControlsEnabled = false
            ),
            contentPadding = PaddingValues(bottom = cardSpace),
            onMapClick = { selectedKey = null }
        ) {
            MapEffect(Unit) { mapReady = true }
            if (mapVenues.isNotEmpty()) {
                val icon = rememberRecordMarkerIcon()
                for (venue in mapVenues) {
                    key(venue.key) {
                        Marker(
                            state = rememberUpdatedMarkerState(venue.coordinate),
                            title = venue.name,
                            icon = icon,
                            anchor = RecordMarkerAnchor,
                            onClick = {
                                selectedKey = venue.key
                                true
                            }
                        )
                    }
                }
            }
        }

        if (!hasRecordedVenues) {
            Box(Modifier
                .matchParentSize()
                .background(Color.Black.copy(alpha = 0.55f)))
        }

        when {
            isLoadingVenues -> CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
                color = EncoColors.Primary
            )

            mapVenues.isEmpty() -> Text(
                text = if (hasRecordedVenues) {
                    "공연장 위치를 불러오지 못했어요"
                } else {
                    "아직 기록한 공연장이 없어요"
                },
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(EncoSpacing.Space16),
                style = EncoType.Body,
                color = if (hasRecordedVenues) EncoColors.TextSecondary else EncoColors.TextPrimary
            )
        }

        if (selectedVenue != null) {
            VenueCard(
                venue = selectedVenue,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(EncoSpacing.Space16)
                    .onSizeChanged { cardHeight = it.height }
            )
        }
    }
}

@Composable
private fun VenueCard(venue: MapVenue, modifier: Modifier = Modifier) {
    Column(
        modifier
            .fillMaxWidth()
            .background(EncoColors.Background, RoundedCornerShape(EncoRadius.Md))
            .padding(EncoSpacing.Space16),
        verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space4)
    ) {
        Text(venue.name, style = EncoType.BodyStrong, color = EncoColors.TextPrimary)
        if (!venue.address.isNullOrBlank()) {
            Text(venue.address, style = EncoType.BodySmall, color = EncoColors.TextSecondary)
        }
        Text("기록 ${venue.recordCount}건", style = EncoType.Caption, color = EncoColors.TextHighlight)
    }
}
