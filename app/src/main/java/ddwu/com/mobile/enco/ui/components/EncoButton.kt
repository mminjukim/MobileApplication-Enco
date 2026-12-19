package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSize
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun EncoButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(EncoSize.ButtonHeight),
        colors = ButtonDefaults.buttonColors(
            containerColor = EncoColors.Primary,
            contentColor = EncoColors.OnPrimary,
            disabledContainerColor = EncoColors.Divider,
            disabledContentColor = EncoColors.TextSecondary,
        ),
        shape = RoundedCornerShape(EncoRadius.Sm),
        enabled = enabled
    ) {
        Text(
            text = text,
            style = EncoType.BodyStrong,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1D39, widthDp = 360)
@Composable
private fun Preview() {
    Column(
        modifier = Modifier.padding(EncoSpacing.Space16),
        verticalArrangement = Arrangement.spacedBy(
            EncoSpacing.Space12
        )
    ) {
        EncoButton(
            text = "완료 (1명)",
            onClick = {},
            modifier = Modifier.fillMaxWidth()
        )

        EncoButton(
            text = "완료 (0명)",
            onClick = {},
            modifier = Modifier.fillMaxWidth(),
            enabled = false
        )
    }
}