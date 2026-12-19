package ddwu.com.mobile.enco.ui.main

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ddwu.com.mobile.enco.ui.components.RecordItem
import ddwu.com.mobile.enco.ui.theme.EncoBorder
import ddwu.com.mobile.enco.ui.theme.EncoColors
import ddwu.com.mobile.enco.ui.theme.EncoRadius
import ddwu.com.mobile.enco.ui.theme.EncoSize
import ddwu.com.mobile.enco.ui.theme.EncoSpacing
import ddwu.com.mobile.enco.ui.theme.EncoTheme
import ddwu.com.mobile.enco.ui.theme.EncoType

@Composable
fun MainScreen(
    viewModel: RecordViewModel,
    onAddRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    MainContent(uiState, onAddRecord, modifier)
}

@Composable
fun MainContent(
    uiState: RecordListUiState,
    onAddRecord: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier
        .fillMaxSize()
        .background(EncoColors.Background)) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(56.dp)
                .padding(top = EncoSpacing.Space20, start = EncoSpacing.Space16),
            contentAlignment = Alignment.CenterStart
        ) {
            Text(
                buildAnnotatedString {
                    append("Enco")
                    withStyle(SpanStyle(color = EncoColors.Primary)) { append(".") }
                },
                style = EncoType.Title,
                color = EncoColors.TextPrimary
            )
        }

        Box(Modifier
            .weight(1f)
            .fillMaxWidth(), contentAlignment = Alignment.Center) {
            when (uiState) {
                RecordListUiState.Loading -> CircularProgressIndicator(color = EncoColors.Primary)
                RecordListUiState.Error -> Text(
                    "기록을 불러오지 못했습니다.",
                    color = EncoColors.TextSecondary,
                    style = EncoType.BodySmall
                )

                is RecordListUiState.Ready -> if (uiState.records.isEmpty()) {
                    Text(
                        "아직 기록이 없습니다.",
                        color = EncoColors.TextSecondary,
                        style = EncoType.BodySmall
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = EncoSize.Fab + EncoSpacing.Space16)
                    ) {
                        items(uiState.records, key = { it.id }) { record ->
                            RecordItem(
                                record.title,
                                record.artists,
                                record.venueAndDate,
                                record.review,
                                record.imageUri
                            )
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = onAddRecord,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(EncoSpacing.Space16)
                    .size(EncoSize.Fab)
                    .semantics { contentDescription = "기록 추가" },
                shape = RoundedCornerShape(EncoRadius.Md),
                containerColor = EncoColors.Accent,
                contentColor = EncoColors.OnAccent
            ) {
                Text("+", style = EncoType.Headline)
            }
        }

        HorizontalDivider(thickness = EncoBorder.Hairline, color = EncoColors.Divider)
        Row(Modifier.fillMaxWidth().padding(bottom = EncoSpacing.Space4)) {
            MainTab("기록", selectedTab = true, Modifier.weight(1f))
            MainTab("지도", selectedTab = false, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MainTab(label: String, selectedTab: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier
            .height(EncoSize.TouchTargetMin)
            .semantics { selected = selectedTab },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(EncoSpacing.Space8)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(EncoBorder.Strong)
                .background(if (selectedTab) EncoColors.Primary else Color.Transparent)
        )
        Text(
            label,
            style = EncoType.Body,
            color = if (selectedTab) EncoColors.TextPrimary else EncoColors.TextSecondary
        )
    }
}

@Preview(widthDp = 360, heightDp = 708)
@Composable
private fun MainScreenPreview() {
    EncoTheme {
        MainContent(
            uiState = RecordListUiState.Ready(
                listOf(
                    RecordItemUiState(
                        1,
                        "새벽 재즈 세션",
                        "새벽 재즈 트리오",
                        "홍대 라이브 클럽 2026.11.14",
                        "베이스 솔로가 특히 좋았다"
                    ),
                    RecordItemUiState(
                        2,
                        "인디 밴드 야간 공연",
                        "밤 산책 밴드",
                        "성수 공연장 2026.11.02",
                        "사운드가 깔끔하고 따뜻했다"
                    ),
                )
            ),
            onAddRecord = {}
        )
    }
}
