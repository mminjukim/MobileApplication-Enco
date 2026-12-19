package ddwu.com.mobile.enco.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.tooling.preview.Preview
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun SearchBar(
    state: TextFieldState,
    onSearch: () -> Unit,
    placeholder: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = EncoSpacing.Space20,
                end = EncoSpacing.Space4,
                top = EncoSpacing.Space8,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)
    ) {
        BasicTextField(
            state = state,
            lineLimits = TextFieldLineLimits.SingleLine,
            textStyle = EncoType.Body.copy(
                color = EncoColors.TextPrimary
            ),
            cursorBrush = SolidColor(EncoColors.Primary),
            decorator = { innerTextField ->
                Column(
                    verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)
                ) {
                    Box {
                        if (state.text.isEmpty()) {
                            Text(
                                style = EncoType.Body,
                                color = EncoColors.TextSecondary,
                                text = placeholder
                            )
                        }
                        innerTextField()
                    }
                    HorizontalDivider(
                        thickness = EncoBorder.Hairline,
                        color = EncoColors.Divider
                    )
                }
            },
            modifier = Modifier.weight(1f),
        )
        TextButton(
            onClick = onSearch,
            enabled = enabled && state.text.isNotBlank(),
        ) {
            Text(
                style = EncoType.BodyStrong,
                text = "검색",
                color = EncoColors.Primary,
                modifier = Modifier.padding(bottom = EncoSpacing.Space8)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFF0B1D39, widthDp = 360)
@Composable
private fun Preview() {
    SearchBar(
        rememberTextFieldState(),
        {},
        "아티스트 이름을 입력하세요",
    )
}