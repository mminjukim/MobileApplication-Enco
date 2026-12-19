package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.dp
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.drawable.toBitmap
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptor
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

@OptIn(MapsComposeExperimentalApi::class)
@Composable
fun RecordVenueMap(coordinate: LatLng?, venueName: String) {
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
            zoomGesturesEnabled = true,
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
            Marker(
                state = rememberUpdatedMarkerState(coordinate),
                title = venueName,
                icon = rememberRecordMarkerIcon(),
                anchor = RecordMarkerAnchor
            )
        }
    }
}


internal val RecordMarkerAnchor = Offset(0.5f, 37f / 40f)

@Composable
internal fun rememberRecordMarkerIcon(): BitmapDescriptor? {
    val resources = LocalResources.current
    val configuration = LocalConfiguration.current
    return remember(resources, configuration) {
        ResourcesCompat.getDrawable(resources, R.drawable.ic_marker, null)
            ?.toBitmap()
            ?.let(BitmapDescriptorFactory::fromBitmap)
    }
}
