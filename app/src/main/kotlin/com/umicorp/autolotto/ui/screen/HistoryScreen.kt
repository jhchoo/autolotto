@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.umicorp.autolotto.ui.screen

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.pullToRefresh
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.umicorp.autolotto.R
import com.umicorp.autolotto.data.Purchase
import com.umicorp.autolotto.generator.SmartFilterSettings
import com.umicorp.autolotto.generator.SmartNumberGenerator
import com.umicorp.autolotto.ui.appViewModel
import com.umicorp.autolotto.ui.theme.LgAmber
import com.umicorp.autolotto.ui.theme.LgGold
import com.umicorp.autolotto.ui.theme.LgTeal
import com.umicorp.autolotto.ui.theme.MotionSpecs
import com.umicorp.autolotto.ui.util.formatNumber
import com.umicorp.autolotto.ui.util.localizedRank
import com.umicorp.autolotto.ui.vm.HistoryViewModel
import kotlinx.coroutines.delay

/**
 * 구매/당첨 기록 (원본 history_screen.dart 1:1) — Lucky Gloss 리디자인.
 *
 * 로그인 상태면 dhlottery에서 최근 구매내역 라이브 조회. 회차별 프로스트 카드(틴트 헤더 + StatusPill),
 * 게임 A~E = 글로시 캔디 볼 6개 + 행별 상태 필. 낙첨 회차는 볼 dimmed로 은은하게 뮤트.
 * 시그니처 모션: 카드 스태거 등장(fade + rise, MotionSpecs.staggerDelay).
 */
@Composable
fun HistoryScreen(modifier: Modifier = Modifier) {
    val vm: HistoryViewModel = appViewModel()
    val purchases by vm.purchases.collectAsState()
    val loading by vm.loading.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val canLoadMore by vm.canLoadMore.collectAsState()
    val error by vm.error.collectAsState()
    val isLoggedIn by vm.isLoggedIn.collectAsState()
    val isLoggingIn by vm.isLoggingIn.collectAsState()
    val smartFilterSettings by vm.smartFilterSettings.collectAsState()

    Scaffold(
        modifier = modifier.creamPageBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.historyTitle), fontWeight = FontWeight.ExtraBold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                actions = {
                    if (isLoggingIn) {
                        Box(
                            modifier = Modifier.size(48.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                    } else {
                        val canRefresh = !loading
                        IconButton(onClick = { vm.loadHistory() }, enabled = canRefresh) {
                            Icon(
                                Icons.Rounded.Refresh,
                                contentDescription = stringResource(R.string.cdRefresh),
                                tint = if (canRefresh) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.38f),
                            )
                        }
                    }
                },
            )
        },
    ) { inner ->
        // 로딩→빈화면→목록 전환을 부드럽게(표준 Crossfade — 1.4.0엔 Expressive 컴포넌트 미수록).
        val phase = when {
            purchases.isNotEmpty() -> 2
            loading || isLoggingIn -> 0
            else -> 1
        }
        Box(Modifier.fillMaxSize().padding(inner)) {
            Crossfade(targetState = phase, label = "historyState") { p ->
                when (p) {
                    0 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            CircularProgressIndicator(
                                color = MaterialTheme.colorScheme.primary,
                                strokeWidth = 3.dp,
                            )
                            Spacer(Modifier.height(16.dp))
                            Text(
                                if (isLoggingIn) stringResource(R.string.historyLoggingIn)
                                else stringResource(R.string.historyLoading),
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        }
                    }

                    1 -> Column(modifier = Modifier.fillMaxSize()) {
                        Box(Modifier.padding(horizontal = 20.dp)) {
                            SmartFilterSummaryCard(settings = smartFilterSettings)
                        }
                        Box(Modifier.weight(1f)) {
                            EmptyState(
                                isLoggedIn = isLoggedIn,
                                isLoggingIn = isLoggingIn,
                                error = error,
                                // 최근 3개월이 비어도 이전 창에 내역이 있을 수 있음 → 빈 화면에서도 더 보기
                                canLoadMore = isLoggedIn && canLoadMore,
                                loadingMore = loadingMore,
                                onLoadMore = vm::loadMore,
                                onRetry = { vm.loadHistory() },
                            )
                        }
                    }

                    else -> {
                        val pullToRefreshState = rememberPullToRefreshState()
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pullToRefresh(
                                    isRefreshing = loading,
                                    state = pullToRefreshState,
                                    enabled = !isLoggingIn,
                                    onRefresh = { if (!isLoggingIn) vm.loadHistory() },
                                ),
                        ) {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 0.dp, bottom = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(16.dp),
                            ) {
                                item(key = "smart_filter_summary") {
                                    SmartFilterSummaryCard(settings = smartFilterSettings)
                                }
                                itemsIndexed(purchases) { i, item ->
                                    HistoryCard(
                                        item = item,
                                        index = i,
                                        smartFilterSettings = smartFilterSettings,
                                    )
                                }
                                if (canLoadMore) {
                                    item { LoadMoreButton(loading = loadingMore, onClick = vm::loadMore) }
                                }
                            }
                            PullToRefreshDefaults.Indicator(
                                modifier = Modifier.align(Alignment.TopCenter),
                                isRefreshing = loading,
                                state = pullToRefreshState,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyState(
    isLoggedIn: Boolean,
    isLoggingIn: Boolean = false,
    error: String?,
    canLoadMore: Boolean = false,
    loadingMore: Boolean = false,
    onLoadMore: () -> Unit = {},
    onRetry: () -> Unit = {},
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (error != null) {
            GlossyIconTile(Icons.Rounded.CloudOff, tint = LgAmber, size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                stringResource(R.string.historyConnectionFailed),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                stringResource(R.string.historyLoadError, error),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
            )
            Spacer(Modifier.height(16.dp))
            FilledTonalButton(onClick = onRetry) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    stringResource(R.string.historyRetry),
                    fontWeight = FontWeight.Bold,
                )
            }
        } else {
            GlossyIconTile(Icons.Rounded.History, tint = LgTeal, size = 64.dp)
            Spacer(Modifier.height(16.dp))
            Text(
                when {
                    isLoggingIn -> stringResource(R.string.historyLoggingIn)
                    isLoggedIn -> stringResource(R.string.historyNoRecords)
                    else -> stringResource(R.string.historyLoginToLoad)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        if (canLoadMore) {
            Spacer(Modifier.height(8.dp))
            LoadMoreButton(loading = loadingMore, onClick = onLoadMore)
        }
    }
}

/** 목록 하단/빈 화면 공용 "더 보기" — 로드 중엔 같은 자리에서 스피너로 교체. */
@Composable
private fun LoadMoreButton(loading: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxWidth().height(48.dp),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        } else {
            TextButton(onClick = onClick) {
                Text(
                    stringResource(R.string.historyLoadMore),
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.ExtraBold,
                )
            }
        }
    }
}

@Composable
private fun HistoryCard(
    item: Purchase,
    index: Int,
    smartFilterSettings: SmartFilterSettings,
) {
    val winner = item.rank != null && item.rank != "nowin"
    val dateStr = "%04d-%02d-%02d".format(item.date.year, item.date.monthValue, item.date.dayOfMonth)

    // 시그니처 모션: 스태거 등장 (fade + rise). ponytail: 스크롤로 재진입 시 재생됨 — 짧고 은은해 허용.
    var shown by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(MotionSpecs.staggerDelay(index).toLong())
        shown = true
    }
    val appear by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = MotionSpecs.emphasized(),
        label = "cardAppear",
    )

    val shape = MaterialTheme.shapes.large
    // 헤더 틴트: 당첨=골드(진하게), 대기=골드(옅게), 낙첨=틸 민트(뮤트).
    val headerAccent = if (item.checked && !winner) LgTeal else LgGold
    val headerBg = lerp(headerAccent, MaterialTheme.colorScheme.surfaceContainerLowest, if (winner) 0.70f else 0.86f)

    SectionCard(
        modifier = Modifier
            .graphicsLayer {
                alpha = appear
                translationY = (1f - appear) * 24.dp.toPx()
            }
            .then(if (winner) Modifier.border(2.dp, LgGold, shape) else Modifier),
        contentPadding = PaddingValues(0.dp),
    ) {
        // 헤더: 제 {n}회 + 날짜 + StatusPill (+ 추첨 완료 시 당첨번호 미니 볼 줄)
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(headerBg)
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        stringResource(R.string.roundLabel, item.round),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        dateStr,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
                when {
                    !item.checked -> StatusPill(stringResource(R.string.statusPending), PillTone.Pending)
                    winner -> StatusPill(
                        stringResource(R.string.rankWithEmoji, localizedRank(item.rank)),
                        PillTone.Win,
                    )
                    else -> StatusPill(stringResource(R.string.statusNoWin), PillTone.Lose)
                }
            }
            // 회차 당첨번호 미니 볼 + 6대 통계 분석(합계·연속·끝수·전멸·저고·홀짝) — 미추첨이면 없음.
            item.winningNumbers?.takeIf { it.isNotEmpty() }?.let { win ->
                Spacer(Modifier.height(10.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    win.forEach { LottoBall(it, size = 24.dp) }
                    item.bonusNumber?.let { b ->
                        Text(
                            "+",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.labelLarge,
                        )
                        LottoBall(b, size = 24.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
                WinningNumberStatsRow(
                    numbers = win,
                    settings = smartFilterSettings,
                )
            }
        }

        // 본문: 게임 A~E — 글로시 볼 + 행별 상태
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item.numbers.forEachIndexed { i, nums ->
                GameRow(
                    letter = ('A' + i).toString(),
                    nums = nums,
                    winningNumbers = item.winningNumbers,
                    bonusNumber = item.bonusNumber,
                    checked = item.checked,
                    gameRank = item.gameRanks?.getOrNull(i),
                )
            }
        }

        // 푸터: 당첨금 (골드 밴드)
        if (winner) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(lerp(LgGold, MaterialTheme.colorScheme.surfaceContainerLowest, 0.70f))
                    .padding(14.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.prizeLabel, formatNumber(item.prize)),
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.ExtraBold,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

/**
 * 게임 1줄: 라벨 + 글로시 볼(당첨 강조/흐림/보너스 림) + 상태 필(우측 고정).
 * 좁은 기기에선 FlowRow 줄바꿈으로 필이 아래줄 왼쪽에 떨어지던 문제 → 볼 크기를 가용 폭에 맞춰
 * 축소해 항상 한 줄 유지 (갤럭시 유효 폭 384dp 사용자 리포트).
 */
@Composable
private fun GameRow(
    letter: String,
    nums: List<Int>,
    winningNumbers: List<Int>?,
    bonusNumber: Int?,
    checked: Boolean,
    gameRank: String?,
) {
    val hasResult = checked && winningNumbers != null
    val gameWinner = gameRank != null && gameRank != "nowin" && gameRank != "pending"
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            letter,
            modifier = Modifier.width(24.dp),
            color = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.ExtraBold,
            style = MaterialTheme.typography.labelLarge,
        )
        // 라벨·필이 자연 폭을 가져간 뒤 남는 폭을 볼들이 나눠 갖는다 (weight=나머지 전부).
        BoxWithConstraints(Modifier.weight(1f)) {
            // 하한 없음: 큰 글씨·긴 필로 폭이 더 좁아져도 필을 침범하는 대신 볼이 계속 줄어든다
            val gaps = (nums.size - 1).coerceAtLeast(0)
            val ball = ((maxWidth - 6.dp * gaps) / nums.size.coerceAtLeast(1))
                .coerceIn(0.dp, 32.dp)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                nums.forEach { n ->
                    val isMatch = winningNumbers?.contains(n) == true
                    val isBonusMatch = bonusNumber != null && bonusNumber == n && gameRank == "rank2"
                    LottoBall(
                        n = n,
                        size = ball,
                        dimmed = hasResult && !(isMatch || isBonusMatch),
                        // 맞은 번호는 잉크 할로 링 — 같은 계열 어두운 림은 볼에 묻혀 안 보임(사용자 피드백)
                        matched = hasResult && (isMatch || isBonusMatch),
                    )
                }
            }
        }
        if (gameRank != null) {
            StatusPill(
                text = if (gameWinner) stringResource(R.string.rankWithEmoji, localizedRank(gameRank))
                else localizedRank(gameRank),
                tone = when {
                    gameWinner -> PillTone.Win
                    gameRank == "pending" -> PillTone.Pending
                    else -> PillTone.Lose
                },
            )
        }
    }
}

/**
 * 당첨번호 6개에 대한 6대 통계(합계·연속·끝수 / 전멸·저고·홀짝) 컴팩트 배지 행.
 * 스마트 번호 추천 기준([settings])에 부합하는 항목은 틸(primary) 색상으로 강조 표시한다.
 */
@Composable
private fun WinningNumberStatsRow(
    numbers: List<Int>,
    settings: SmartFilterSettings,
) {
    val analysis = remember(numbers) { SmartNumberGenerator.analyze(numbers) }
    val matches = remember(analysis, settings) {
        SmartNumberGenerator.evaluateMatches(analysis, settings).asList()
    }
    val labels = lottoAnalysisLabels(analysis)
    val chipShape = RoundedCornerShape(8.dp)

    val matchedBg = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.85f)
    val matchedBorder = MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)
    val matchedText = MaterialTheme.colorScheme.onPrimaryContainer

    val neutralBg = MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.72f)
    val neutralBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    val neutralText = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.72f)

    // 태그 목록처럼 한 줄의 가용 폭을 최대한 채운 뒤 자연스럽게 줄바꿈
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        labels.zip(matches).forEach { (label, isMatched) ->
            Box(
                modifier = Modifier
                    .clip(chipShape)
                    .background(if (isMatched) matchedBg else neutralBg)
                    .border(
                        width = if (isMatched) 0.75.dp else 0.5.dp,
                        color = if (isMatched) matchedBorder else neutralBorder,
                        shape = chipShape,
                    )
                    .padding(horizontal = 4.dp, vertical = 2.dp),
            ) {
                Text(
                    text = label,
                    color = if (isMatched) matchedText else neutralText,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        lineHeight = 13.sp,
                    ),
                    fontWeight = if (isMatched) FontWeight.SemiBold else FontWeight.Medium,
                )
            }
        }
    }
}

/**
 * 구매 기록 최상단에 표시하는 스마트 번호 추천 6대 필터링 기준 요약 카드.
 */
@Composable
private fun SmartFilterSummaryCard(settings: SmartFilterSettings) {
    val labels = listOf(
        stringResource(R.string.smartRangeSum, settings.minSum, settings.maxSum),
        stringResource(R.string.smartRangeConsecutive, settings.maxConsecutive),
        stringResource(R.string.smartRangeLastDigit, settings.maxSameLastDigit),
        stringResource(R.string.smartRangeMissingDecades, settings.minMissingDecades),
        stringResource(R.string.smartRangeHighLow),
        stringResource(R.string.smartRangeOddEven),
    )
    val chipShape = RoundedCornerShape(8.dp)
    val chipBg = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val chipBorder = MaterialTheme.colorScheme.outline.copy(alpha = 0.30f)
    val chipText = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.80f)

    SectionCard(contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = stringResource(R.string.historySmartFilterTitle),
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.height(6.dp))
        // 태그 목록처럼 각 줄 가용 폭을 최대한 채운 뒤 자연스럽게 줄바꿈
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            labels.forEach { label ->
                Box(
                    modifier = Modifier
                        .clip(chipShape)
                        .background(chipBg)
                        .border(0.5.dp, chipBorder, chipShape)
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                ) {
                    Text(
                        text = label,
                        color = chipText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 10.sp,
                            lineHeight = 13.sp,
                        ),
                        fontWeight = FontWeight.Medium,
                    )
                }
            }
        }
    }
}
