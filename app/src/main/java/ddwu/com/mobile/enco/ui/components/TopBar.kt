package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun TopBar(
    title: String,
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(
                start = EncoSpacing.Space4,
                end = EncoSpacing.Space4,
                top = EncoSpacing.Space12
            ),
        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space2, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        BackButton(onBackClick)
        Text(
            modifier = Modifier.fillMaxWidth(),
            text = title,
            style = EncoType.Title,
            color = EncoColors.TextPrimary,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1D39, widthDp = 360)
@Composable
private fun Preview() {
    TopBar(
        "아티스트 검색",
        {}
    )
}