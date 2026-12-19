package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ddwu.com.mobile.enco.R
import ddwu.com.mobile.enco.ui.theme.EncoColors

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    IconButton(
        onClick = onClick,
        modifier = modifier,
    ) {
        Icon(
            modifier = Modifier.size(
                width = 15.dp,
                height = 14.dp
            ),
            painter = painterResource(R.drawable.ic_arrow_back),
            contentDescription = "뒤로가기",
            tint = EncoColors.TextPrimary
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1D39)
@Composable
private fun Preview() {
    BackButton(
        {}
    )
}