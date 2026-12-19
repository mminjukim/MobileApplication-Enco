package ddwu.com.mobile.enco.ui.addrecord

import android.content.ActivityNotFoundException
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import coil3.compose.AsyncImage
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.LatLngBounds
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapEffect
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MapsComposeExperimentalApi
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import ddwu.com.mobile.enco.R
import ddwu.com.mobile.enco.data.repository.CameraPhoto
import ddwu.com.mobile.enco.data.repository.PlaceSearchResult
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSize
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType
import kotlinx.coroutines.launch
import java.io.IOException

@Composable
fun RecordPhotoSection(
    imageUri: String?,
    onImportPhoto: suspend (Uri) -> Boolean,
    onCreateCameraPhoto: suspend () -> CameraPhoto,
    onFinishCameraPhoto: suspend (String, Boolean) -> Boolean,
) {
    val scope = rememberCoroutineScope()
    var chooseSource by rememberSaveable { mutableStateOf(false) }
    var cameraFileName by rememberSaveable { mutableStateOf<String?>(null) }
    var photoError by rememberSaveable { mutableStateOf<String?>(null) }

    val gallery =
        rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) scope.launch {
                if (!onImportPhoto(uri)) photoError = "사진을 가져오지 못했습니다."
            }
        }
    val camera =
        rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val fileName = cameraFileName
            cameraFileName = null
            if (fileName != null) scope.launch {
                if (!onFinishCameraPhoto(fileName, success) && success) {
                    photoError = "촬영한 사진을 열지 못했어요."
                }
            }
        }

    Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
        FieldLabel("대표 사진 (선택)")
        Box(
            Modifier
                .size(EncoSize.PhotoThumb)
                .background(EncoColors.Surface)
                .clickable { photoError = null; chooseSource = true },
            contentAlignment = Alignment.Center
        ) {
            if (imageUri == null) Text(
                "+",
                style = EncoType.Headline,
                color = EncoColors.TextSecondary
            )
            else AsyncImage(
                imageUri,
                "대표 사진",
                Modifier.fillMaxSize(),
                contentScale = ContentScale.Crop
            )
        }
        photoError?.let { Text(it, color = EncoColors.Error, style = EncoType.Caption) }
    }

    if (chooseSource) {
        AlertDialog(
            onDismissRequest = { chooseSource = false },
            title = { Text("대표 사진") },
            confirmButton = {
                TextButton(onClick = {
                    chooseSource = false
                    gallery.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }) { Text("갤러리") }
            },
            dismissButton = {
                TextButton(onClick = {
                    chooseSource = false
                    scope.launch {
                        try {
                            val photo = onCreateCameraPhoto()
                            cameraFileName = photo.fileName
                            camera.launch(photo.uri)
                        } catch (_: IOException) {
                            photoError = "촬영 파일을 만들지 못했어요."
                        } catch (_: ActivityNotFoundException) {
                            val fileName = cameraFileName
                            cameraFileName = null
                            if (fileName != null) {
                                @Suppress("UNUSED_RETURN_VALUE")
                                onFinishCameraPhoto(fileName, false)
                            }
                            photoError = "카메라 앱을 열 수 없어요."
                        }
                    }
                }) { Text("카메라") }
            }
        )
    }
}

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun RecordVenueSection(
    state: AddRecordUiState,
    onVenueChange: (String, String?, Double, Double, String?) -> Unit,
    onSearchPlaces: suspend (String) -> List<PlaceSearchResult>,
    preview: Boolean
) {
    var showSearch by rememberSaveable { mutableStateOf(false) }
    val coordinate = state.latitude?.let { latitude ->
        state.longitude?.let { longitude -> LatLng(latitude, longitude) }
    }

    Column(verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)) {
        FieldLabel("장소")
        Text(
            state.venueName.ifBlank { "장소를 검색하세요" },
            Modifier
                .fillMaxWidth()
                .clickable { showSearch = true }, style = EncoType.Body,
            color = if (state.venueName.isBlank()) EncoColors.TextSecondary else EncoColors.TextPrimary
        )
        RecordDivider()
        state.address?.let { Text(it, style = EncoType.Caption, color = EncoColors.TextSecondary) }
        if (preview) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(EncoColors.Surface)
            )
        } else {
            val resources = LocalResources.current
            val configuration = LocalConfiguration.current
            val target = coordinate ?: LatLng(37.5665, 126.9780)
            val zoom = if (coordinate == null) 13f else 15f
            val camera = rememberCameraPositionState {
                position = CameraPosition.fromLatLngZoom(target, zoom)
            }
            GoogleMap(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp),
                cameraPositionState = camera,
                properties = MapProperties(
                    latLngBoundsForCameraTarget = LatLngBounds(target, target)
                ),
                uiSettings = MapUiSettings(
                    scrollGesturesEnabled = false,
                    zoomGesturesEnabled = false,
                    rotationGesturesEnabled = false,
                    tiltGesturesEnabled = false,
                    zoomControlsEnabled = false
                )
            ) {
                MapEffect(target, zoom) { map ->
                    map.setLatLngBoundsForCameraTarget(LatLngBounds(target, target))
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(target, zoom))
                }
                if (coordinate != null) {
                    val icon = remember(resources, configuration) {
                        ResourcesCompat.getDrawable(resources, R.drawable.ic_marker, null)
                            ?.toBitmap()
                            ?.let(BitmapDescriptorFactory::fromBitmap)
                    }
                    Marker(
                        state = rememberUpdatedMarkerState(coordinate),
                        title = state.venueName,
                        icon = icon,
                        anchor = Offset(0.5f, 37f / 40f)
                    )
                }
            }
        }
    }

    if (showSearch) {
        PlaceSearchDialog(
            onDismiss = { showSearch = false },
            onSearch = onSearchPlaces,
            onSelected = { place ->
                onVenueChange(
                    place.name, place.address,
                    place.latitude, place.longitude, place.id
                )
                showSearch = false
            }
        )
    }
}
