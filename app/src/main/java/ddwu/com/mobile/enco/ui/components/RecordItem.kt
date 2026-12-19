package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import coil3.compose.AsyncImage
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSize
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun RecordItem(
    title: String,
    artists: String,
    venueAndDate: String,
    review: String,
    imageUri: String?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier.fillMaxWidth().padding(
            start = EncoSpacing.Space16,
            top = EncoSpacing.Space16,
            end = EncoSpacing.Space16
        ),
        verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space16)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space12)) {
            Box(Modifier.size(EncoSize.PhotoThumb).background(EncoColors.Surface)) {
                if (imageUri != null) {
                    AsyncImage(
                        model = imageUri,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                }
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)
            ) {
                RecordLine(title, EncoType.BodyStrong, EncoColors.TextPrimary)
                RecordLine(artists, EncoType.BodySmall, EncoColors.TextSecondary)
                RecordLine(venueAndDate, EncoType.Label, EncoColors.TextSecondary)
                RecordLine(review, EncoType.BodySmall, EncoColors.TextPrimary)
            }
        }
        HorizontalDivider(thickness = EncoBorder.Hairline, color = EncoColors.Divider)
    }
}

@Composable
private fun RecordLine(text: String, style: TextStyle, color: Color) {
    Text(text, style = style, color = color, maxLines = 1, overflow = TextOverflow.Ellipsis)
}
