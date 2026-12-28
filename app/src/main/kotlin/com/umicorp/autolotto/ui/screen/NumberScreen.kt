@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)

package com.umicorp.autolotto.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Casino
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Surface
import com.umicorp.autolotto.generator.LottoStrategy
import com.umicorp.autolotto.generator.SmartFilterSettings
import com.umicorp.autolotto.generator.SmartNumberGenerator
import com.umicorp.autolotto.generator.StrategyType
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.umicorp.autolotto.R
import com.umicorp.autolotto.ui.appViewModel
import com.umicorp.autolotto.ui.theme.LgAmber
import com.umicorp.autolotto.ui.theme.LgTeal
import com.umicorp.autolotto.ui.theme.MotionSpecs
import com.umicorp.autolotto.ui.util.formatNumber
import com.umicorp.autolotto.ui.util.formatPurchaseSchedule
import com.umicorp.autolotto.ui.vm.NumberViewModel
import com.umicorp.autolotto.ui.vm.NumberViewModel.InstantState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.exp
import kotlin.math.roundToInt

enum class SlotMode { AUTO, SMART, MANUAL }

/**
 * 자동 구매 번호 설정 (원본 number_screen.dart 1:1) — Lucky Gloss 리디자인.
 *
 * 5슬롯 모델(null=미설정 / emptyList=자동 / [-1]=스마트 / [6수동번호]). 슬롯별 수동/자동/스마트 토글, 1~45 그리드(6개 제한),
 * 게임 요약, 저장 → SecureStore manual_numbers(JSON 5슬롯). 인코딩은 AppContainer.saveManualGames와 동일.
 *
 * 시그니처 모션: 공 프레스/선택 스프링(LottoBall 내장) + 수동/자동/스마트 토글 인디케이터 bouncy 슬라이드.
 */
@Composable
fun NumberScreen(modifier: Modifier = Modifier) {
    val vm: NumberViewModel = appViewModel()
    val autoEnabled by vm.autoEnabled.collectAsState()
    val loaded by vm.games.collectAsState()
    val gamesLoadFailed by vm.gamesLoadFailed.collectAsState()
    val isLoggedIn by vm.isLoggedIn.collectAsState()
    val lastRound by vm.lastPurchasedRound.collectAsState()
    val instantState by vm.instantState.collectAsState()

    // 편집용 로컬 상태(원본 _NumberScreenState).
    val games = remember { mutableStateListOf<List<Int>?>(null, null, null, null, null) }
    var initialized by remember { mutableStateOf(false) }
    var currentSlot by remember { mutableStateOf(0) }

    val serverHealth by vm.serverHealth.collectAsState()
    val isLoggingIn by vm.isLoggingIn.collectAsState()
    val autoLoginFailed by vm.autoLoginFailed.collectAsState()
    val hydrationFailed by vm.hydrationFailed.collectAsState()
    val context = LocalContext.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val haptic = LocalHapticFeedback.current
    val scrollState = rememberScrollState()

    // 확정 버튼 팝(눌림 0.92 → 오버슛 복귀) — 확정이 접수됐다는 즉각 피드백 (사용자 피드백).
    val confirmPop = remember { Animatable(1f) }

    var slotMode by remember { mutableStateOf(SlotMode.AUTO) }
    var selected by remember { mutableStateOf(emptySet<Int>()) }
    var fillRemainingRandomly by remember { mutableStateOf(false) }

    fun syncEditorToSlot() {
        val current = games[currentSlot]
        slotMode = when {
            current?.isEmpty() == true -> SlotMode.AUTO
            current?.size == 1 && current[0] == -1 -> SlotMode.SMART
            current != null -> SlotMode.MANUAL
            else -> SlotMode.AUTO
        }
        selected = if (slotMode == SlotMode.MANUAL) current?.toSet() ?: emptySet() else emptySet()
        fillRemainingRandomly = slotMode == SlotMode.MANUAL && (current?.size in 1..5)
    }

    fun confirmSlot() {
        if (slotMode == SlotMode.MANUAL) {
            val canConfirm = if (fillRemainingRandomly) selected.isNotEmpty() else selected.size == 6
            if (!canConfirm) return
        }
        val finalizedManual = if (slotMode == SlotMode.MANUAL) {
            selected.sorted()
        } else emptyList()

        games[currentSlot] = when (slotMode) {
            SlotMode.AUTO -> emptyList()
            SlotMode.SMART -> listOf(-1)
            SlotMode.MANUAL -> finalizedManual
        }
        vm.saveConfig(games.toList())

        // 미확정된 다음 슬롯 탐색 (현재 슬롯 이후 -> 없으면 처음부터 현재 슬롯 이전)
        val nextUnconfirmedSlot = (currentSlot + 1 until 5).firstOrNull { games[it] == null }
            ?: (0 until currentSlot).firstOrNull { games[it] == null }

        if (nextUnconfirmedSlot != null) {
            currentSlot = nextUnconfirmedSlot
            scope.launch {
                scrollState.animateScrollTo(0)
            }
        } else {
            scope.launch {
                scrollState.animateScrollTo(scrollState.maxValue)
            }
        }
        syncEditorToSlot()
        haptic.performHapticFeedback(HapticFeedbackType.Confirm)
        scope.launch { confirmPop.snapTo(0.92f); confirmPop.animateTo(1f, MotionSpecs.bouncy()) }
    }

    LaunchedEffect(loaded) {
        if (!initialized) {
            for (i in 0 until 5) games[i] = loaded.getOrNull(i)
            currentSlot = (0 until 5).firstOrNull { games[it] == null } ?: 0
            syncEditorToSlot()
            if (loaded.any { it != null }) initialized = true
        }
    }

    // 즉시 구매: 저장된 게임 0개면 설정·저장 안내(이미 이 화면이므로 이동 없이 스낵바).
    // 스낵바는 scope로 분리 — dismiss가 상태를 바꿔 이 이펙트가 재시작(=취소)돼도 표시가 살아남는다.
    LaunchedEffect(instantState) {
        if (instantState is InstantState.NeedsSetup) {
            val msg = context.resources.getString(R.string.instantNeedsSetup)
            scope.launch { snackbar.showSnackbar(msg) }
            vm.dismissInstant()
        }
    }
    InstantPurchaseDialogs(instantState, vm)

    // 전부 자동: 주사위 텀블 연출(~0.95s) 후 실제 적용 — 즉시 적용은 밋밋(사용자 피드백).
    var rollingAllAuto by remember { mutableStateOf(false) }
    var showSmartDialog by remember { mutableStateOf(false) }

    LaunchedEffect(rollingAllAuto) {
        if (rollingAllAuto) {
            delay(950)
            for (i in 0 until 5) games[i] = emptyList()
            selected = emptySet(); slotMode = SlotMode.AUTO
            vm.saveConfig(games.toList())
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            rollingAllAuto = false
        }
    }

    if (showSmartDialog) {
        SmartGeneratorDialog(
            currentSlot = currentSlot,
            vm = vm,
            onDismiss = { showSmartDialog = false },
            onApplyCurrent = { numberSet ->
                selected = numberSet.toSet()
                slotMode = SlotMode.MANUAL
                games[currentSlot] = numberSet.sorted()
                vm.saveConfig(games.toList())
                showSmartDialog = false
            },
        )
    }

    Box(modifier) {
    Scaffold(
        modifier = Modifier.fillMaxSize().creamPageBackground(),
        containerColor = Color.Transparent,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        stringResource(R.string.numberSetupTitle),
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent),
                actions = {
                    when {
                        isLoggingIn -> {
                            Box(
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .size(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                        isLoggedIn -> {
                            Icon(
                                imageVector = Icons.Rounded.CloudDone,
                                contentDescription = stringResource(R.string.statusLoggedIn),
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(end = 16.dp),
                            )
                        }
                        else -> {
                            // 제3 상태(amber): 자격증명은 있는데 자동 로그인 실패 or 설정 로드 실패 —
                            // 조용한 '로그인 풀림'과 구분해 탭으로 즉시 복구(사용자 제보 대응).
                            val connectIssue = hydrationFailed || autoLoginFailed
                            Icon(
                                imageVector = Icons.Rounded.CloudOff,
                                contentDescription = stringResource(
                                    if (connectIssue) R.string.statusConnectRetry else R.string.statusLoginRequired,
                                ),
                                tint = if (connectIssue) LgAmber else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .padding(end = 16.dp)
                                    .then(if (connectIssue) Modifier.clickable { vm.retryConnect() } else Modifier),
                            )
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(scrollState)
                .padding(20.dp),
        ) {
            if (!autoEnabled) {
                TonalCard(accent = LgAmber, contentPadding = PaddingValues(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.WarningAmber,
                            null,
                            tint = LgAmber,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.bannerEnableAutoPurchase),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
            // 스마트 번호 추천
            Card(
                onClick = { showSmartDialog = true },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.70f),
                ),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlossyIconTile(
                        icon = Icons.Rounded.AutoAwesome,
                        tint = MaterialTheme.colorScheme.primary,
                        size = 36.dp,
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            stringResource(R.string.buttonSmartGenerate),
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        Text(
                            stringResource(R.string.smartGeneratorSubtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f),
                            maxLines = 1,
                        )
                    }
                    Icon(
                        Icons.Rounded.ChevronRight,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
            Spacer(Modifier.height(16.dp))

            SlotTabs(
                games = games,
                currentSlot = currentSlot,
                // 같은 슬롯 재탭은 무시 — 재동기화로 편집 중 선택이 리셋되는 것 방지 (P6).
                onSelect = { if (it != currentSlot) { currentSlot = it; syncEditorToSlot() } },
            )
            Spacer(Modifier.height(4.dp))

            // 전부 자동 / 전부 초기화
            val hasAnyConfirmed = games.any { it != null }
            val allAuto = games.all { it != null && it.isEmpty() }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (hasAnyConfirmed) {
                    TextButton(
                        onClick = {
                            for (i in 0 until 5) games[i] = null
                            currentSlot = 0
                            selected = emptySet()
                            slotMode = SlotMode.AUTO
                            vm.saveConfig(games.toList())
                            syncEditorToSlot()
                        },
                    ) {
                        Icon(Icons.Rounded.Refresh, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(4.dp))
                        Text(
                            stringResource(R.string.buttonAllReset),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.error,
                        )
                    }
                } else {
                    Spacer(Modifier.width(1.dp))
                }
                TextButton(
                    onClick = { rollingAllAuto = true },
                    enabled = !allAuto && !rollingAllAuto,
                ) {
                    Icon(Icons.Rounded.AutoAwesome, null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.buttonAllAuto), fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(4.dp))

            // 자동/스마트/수동 토글 — bouncy 스프링 슬라이드 인디케이터.
            ModeToggle(
                mode = slotMode,
                onChange = { mode ->
                    if (mode == SlotMode.SMART && games[currentSlot] == null) {
                        // 게임확정한 적 없는 곳에서 스마트를 누르면 3개 선택 기본으로 초기화
                        vm.resetSlotSmartStrategies(currentSlot)
                    }
                    slotMode = mode
                },
            )
            Spacer(Modifier.height(16.dp))

            when (slotMode) {
                SlotMode.AUTO -> {
                    AutoSlotCard()
                }
                SlotMode.SMART -> {
                    val slotStrategiesMap by vm.slotSmartStrategies.collectAsState()
                    val currentSlotStrategies = slotStrategiesMap[currentSlot] ?: setOf(
                        StrategyType.BALANCED,
                        StrategyType.HOT_FOCUS,
                        StrategyType.COLD_FOCUS,
                    )
                    SmartSlotCard(
                        selectedStrategies = currentSlotStrategies,
                        onToggleStrategy = { type -> vm.toggleSlotSmartStrategy(currentSlot, type) },
                    )
                }
                SlotMode.MANUAL -> {
                    NumberGrid(selected = selected, onToggle = { n ->
                        selected = when {
                            n in selected -> selected - n
                            selected.size < 6 -> selected + n
                            else -> selected
                        }
                    })
                    Spacer(Modifier.height(12.dp))
                    SelectedNumbers(selected)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { fillRemainingRandomly = !fillRemainingRandomly }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                            Checkbox(
                                checked = fillRemainingRandomly,
                                onCheckedChange = { fillRemainingRandomly = it },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary,
                                ),
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Text(
                            stringResource(R.string.manualFillRemainingRandom),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (fillRemainingRandomly) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (fillRemainingRandomly) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(24.dp))

            // 확정 / 초기화
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedButton(
                    onClick = {
                        selected = emptySet()
                        games[currentSlot] = null
                        slotMode = SlotMode.AUTO
                        vm.resetSlotSmartStrategies(currentSlot)
                        vm.saveConfig(games.toList())
                    },
                    modifier = Modifier.weight(1f).height(56.dp),
                    shape = CircleShape,
                    contentPadding = PaddingValues(horizontal = 8.dp) // 버튼 좌우 여백 축소
                ) { Text(stringResource(R.string.buttonReset), fontWeight = FontWeight.SemiBold) }
                val isManualConfirmable = if (fillRemainingRandomly) {
                    selected.isNotEmpty()
                } else {
                    selected.size == 6
                }
                CtaButton(
                    onClick = { confirmSlot() },
                    enabled = slotMode != SlotMode.MANUAL || isManualConfirmable,
                    modifier = Modifier.weight(2f).graphicsLayer {
                        scaleX = confirmPop.value
                        scaleY = confirmPop.value
                    },
                ) {
                    Text(
                        stringResource(R.string.buttonConfirmGame, ('A' + currentSlot).toString()),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(24.dp))

            val slotStrategiesMap by vm.slotSmartStrategies.collectAsState()
            GameSummary(
                games = games,
                slotSmartStrategies = slotStrategiesMap,
                currentSlot = currentSlot,
                onSelectSlot = { i ->
                    if (i != currentSlot) {
                        currentSlot = i
                        syncEditorToSlot()
                    }
                    scope.launch {
                        scrollState.animateScrollTo(0)
                    }
                },
                onRemove = { i ->
                    games[i] = null
                    vm.resetSlotSmartStrategies(i)
                    vm.saveConfig(games.toList())
                    // 현재 슬롯을 지우면 편집기(토글·그리드)도 함께 비운다(P1).
                    if (i == currentSlot) syncEditorToSlot()
                },
            )
            Spacer(Modifier.height(16.dp))

            if (gamesLoadFailed) {
                TextButton(
                    onClick = { vm.loadSavedGames() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        stringResource(R.string.numbersLoadRetry),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
            Spacer(Modifier.height(12.dp))

            val localAutoGames = games.count { it?.isEmpty() == true }
            val localManualGames = games.count { it?.isNotEmpty() == true }
            // 즉시 구매 — 저장된 슬롯으로 지금 결제(설정 → 저장 → 구매 흐름). 미저장 변경은 저장 유도.
            InstantPurchaseCta(
                isLoggedIn = isLoggedIn,
                serverHealth = serverHealth,
                purchasedThisRound = lastRound >= vm.currentRound,
                saleOpen = vm.isSaleOpenNow(),
                autoGames = localAutoGames,
                manualGames = localManualGames,
                onTap = {
                    vm.onInstantTap()
                },
            )
            Spacer(Modifier.height(24.dp))
        }
    }
    // 스캐폴드 위에 겹치는 풀스크린 오버레이(스크림+주사위 텀블) — 같은 Box 자식이라 최상단에 그려진다.
    DiceRollOverlay(visible = rollingAllAuto)
    }
}

/** 전부 자동 주사위 텀블 오버레이 — 스크림 위에서 주사위 타일이 회전·바운스하며 착지(~0.95s). */
@Composable
private fun DiceRollOverlay(visible: Boolean) {
    AnimatedVisibility(visible, enter = fadeIn(), exit = fadeOut()) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.30f))
                // 연출 중 아래 컨트롤로 터치가 통과하지 않도록 스크림이 입력을 소비(P3).
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {},
            contentAlignment = Alignment.Center,
        ) {
            val rotation = remember { Animatable(-540f) }
            val scale = remember { Animatable(0.3f) }
            LaunchedEffect(Unit) {
                launch { scale.animateTo(1f, MotionSpecs.bouncy()) }
                rotation.animateTo(0f, tween(900, easing = FastOutSlowInEasing))
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.graphicsLayer {
                        rotationZ = rotation.value
                        scaleX = scale.value
                        scaleY = scale.value
                    },
                ) { GlossyIconTile(icon = Icons.Rounded.Casino, tint = LgTeal, size = 88.dp) }
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.rollingAllAuto),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}

/** A~E 게임 슬롯 칩 — 흰 필 + 설정 완료 체크, 선택 슬롯은 틸 컨테이너 틴트. */
@Composable
private fun SlotTabs(
    games: List<List<Int>?>,
    currentSlot: Int,
    onSelect: (Int) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
        for (i in 0 until 5) {
            val isCurrent = i == currentSlot
            val configured = games[i] != null
            val bg by animateColorAsState(
                if (isCurrent) MaterialTheme.colorScheme.primaryContainer
                else MaterialTheme.colorScheme.surfaceContainerLowest,
                animationSpec = MotionSpecs.gentle(),
                label = "slotBg",
            )
            Row(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .clip(CircleShape)
                    .background(bg)
                    .border(
                        1.dp,
                        if (isCurrent) MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant,
                        CircleShape,
                    )
                    .clickable { onSelect(i) },
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // 확정 시 체크가 바운스로 팝인 — 상단에서도 확정 접수가 보이게.
                AnimatedVisibility(
                    configured,
                    enter = scaleIn(MotionSpecs.bouncy()) + fadeIn(),
                    exit = scaleOut() + fadeOut(),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Rounded.Check,
                            null,
                            tint = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Spacer(Modifier.width(2.dp))
                    }
                }
                Text(
                    ('A' + i).toString(),
                    color = if (isCurrent) MaterialTheme.colorScheme.onPrimaryContainer
                    else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold,
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

/** 자동/스마트/수동 세그먼트 토글 — 민트 인디케이터가 bouncy 스프링으로 슬라이드. */
@Composable
private fun ModeToggle(mode: SlotMode, onChange: (SlotMode) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerLowest)
            .border(1.dp, scheme.outlineVariant, CircleShape),
    ) {
        val third = maxWidth / 3
        val indicatorX by animateDpAsState(
            targetValue = when (mode) {
                SlotMode.AUTO -> 0.dp
                SlotMode.SMART -> third
                SlotMode.MANUAL -> third * 2
            },
            animationSpec = MotionSpecs.bouncy(),
            label = "modeIndicator",
        )
        Box(
            Modifier
                .offset(x = indicatorX)
                .width(third)
                .fillMaxHeight()
                .padding(4.dp)
                .clip(CircleShape)
                .background(
                    Brush.horizontalGradient(
                        listOf(lerp(LgTeal, Color.White, 0.80f), lerp(LgTeal, Color.White, 0.60f)),
                    ),
                )
                .border(1.dp, LgTeal.copy(alpha = 0.35f), CircleShape),
        )
        Row(Modifier.fillMaxSize()) {
            ModeLabel(
                text = stringResource(R.string.modeAuto),
                active = mode == SlotMode.AUTO,
                onClick = { onChange(SlotMode.AUTO) },
                modifier = Modifier.weight(1f),
            )
            ModeLabel(
                text = stringResource(R.string.modeSmart),
                active = mode == SlotMode.SMART,
                onClick = { onChange(SlotMode.SMART) },
                modifier = Modifier.weight(1f),
            )
            ModeLabel(
                text = stringResource(R.string.modeManual),
                active = mode == SlotMode.MANUAL,
                onClick = { onChange(SlotMode.MANUAL) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun ModeLabel(text: String, active: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val color by animateColorAsState(
        if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
        animationSpec = MotionSpecs.gentle(),
        label = "modeLabel",
    )
    Box(
        modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, color = color, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleSmall)
    }
}

/** 1~45 글로시 볼 6열 그리드 — 탭 시 LottoBall 내장 프레스/오버슛 스프링. */
@Composable
private fun NumberGrid(selected: Set<Int>, onToggle: (Int) -> Unit) {
    SectionCard(contentPadding = PaddingValues(14.dp)) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val gap = 8.dp
            val ballSize = (maxWidth - gap * 5) / 6
            FlowRow(
                maxItemsInEachRow = 6,
                horizontalArrangement = Arrangement.spacedBy(gap, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(gap),
                modifier = Modifier.fillMaxWidth(),
            ) {
                for (n in 1..45) {
                    LottoBall(
                        n = n,
                        size = ballSize,
                        selected = n in selected,
                        onClick = { onToggle(n) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedNumbers(selected: Set<Int>) {
    SectionCard(contentPadding = PaddingValues(16.dp)) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                stringResource(R.string.selectionCount, selected.size),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.width(8.dp))
            selected.sorted().forEach {
                LottoBall(it, size = 36.dp, modifier = Modifier.padding(end = 6.dp))
            }
        }
    }
}

@Composable
private fun AutoSlotCard() {
    SectionCard(contentPadding = PaddingValues(32.dp)) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlossyIconTile(
                icon = Icons.Rounded.Casino,
                tint = LgTeal,
                size = 56.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.autoNumberTitle),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                stringResource(R.string.autoNumberSubtitle),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}

@Composable
private fun SmartSlotCard(
    selectedStrategies: Set<StrategyType>,
    onToggleStrategy: (StrategyType) -> Unit,
) {
    SectionCard(contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp)) {
        Column(
            Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            GlossyIconTile(
                icon = Icons.Rounded.AutoAwesome,
                tint = LgAmber,
                size = 56.dp,
            )
            Spacer(Modifier.height(14.dp))
            Text(
                stringResource(R.string.smartSlotTitle),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = when (selectedStrategies.size) {
                    3 -> stringResource(R.string.smartSlotSubtitleAll)
                    1 -> stringResource(R.string.smartSlotSubtitleSingle)
                    else -> stringResource(R.string.smartSlotSubtitleMulti, selectedStrategies.size)
                },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(14.dp))

            // 체크박스 3가지: [ ]균형  [ ]다출  [ ]미출
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SmartStrategyCheckboxItem(
                    label = stringResource(R.string.smartStrategyCheckBalanced),
                    checked = StrategyType.BALANCED in selectedStrategies,
                    onToggle = { onToggleStrategy(StrategyType.BALANCED) },
                )
                SmartStrategyCheckboxItem(
                    label = stringResource(R.string.smartStrategyCheckHot),
                    checked = StrategyType.HOT_FOCUS in selectedStrategies,
                    onToggle = { onToggleStrategy(StrategyType.HOT_FOCUS) },
                )
                SmartStrategyCheckboxItem(
                    label = stringResource(R.string.smartStrategyCheckCold),
                    checked = StrategyType.COLD_FOCUS in selectedStrategies,
                    onToggle = { onToggleStrategy(StrategyType.COLD_FOCUS) },
                )
            }
        }
    }
}

@Composable
private fun SmartStrategyCheckboxItem(
    label: String,
    checked: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggle() }
            .padding(horizontal = 4.dp, vertical = 4.dp),
    ) {
        CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
            Checkbox(
                checked = checked,
                onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(
                    checkedColor = MaterialTheme.colorScheme.primary,
                ),
            )
        }
        Spacer(Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (checked) FontWeight.Bold else FontWeight.Normal,
            color = if (checked) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun GameSummary(
    games: List<List<Int>?>,
    slotSmartStrategies: Map<Int, Set<StrategyType>> = emptyMap(),
    currentSlot: Int,
    onSelectSlot: (Int) -> Unit = {},
    onRemove: (Int) -> Unit,
) {
    SectionCard {
        SectionHeader(stringResource(R.string.gameSummaryTitle))
        Spacer(Modifier.height(8.dp))
        for (i in 0 until 5) {
            val g = games[i]
            val confirmed = g != null
            val selecting = g == null && i == currentSlot
            val label = when {
                g == null -> if (selecting) stringResource(R.string.gameSummarySelecting)
                else stringResource(R.string.gameSummaryNotSet)
                g.isEmpty() -> stringResource(R.string.gameSummaryAuto)
                g.size == 1 && g[0] == -1 -> {
                    val strategies = slotSmartStrategies[i] ?: setOf(
                        StrategyType.BALANCED,
                        StrategyType.HOT_FOCUS,
                        StrategyType.COLD_FOCUS,
                    )
                    if (strategies.size == 3) {
                        stringResource(R.string.gameSummarySmart)
                    } else {
                        val names = strategies.map { type ->
                            when (type) {
                                StrategyType.BALANCED -> stringResource(R.string.smartStrategyCheckBalanced)
                                StrategyType.HOT_FOCUS -> stringResource(R.string.smartStrategyCheckHot)
                                StrategyType.COLD_FOCUS -> stringResource(R.string.smartStrategyCheckCold)
                            }
                        }.joinToString("/")
                        stringResource(R.string.gameSummarySmartCustom, names)
                    }
                }
                g.size in 1..5 -> stringResource(R.string.gameSummarySemiAuto, g.joinToString(", "))
                else -> g.joinToString(", ")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onSelectSlot(i) }
                    .padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(9.dp))
                        .background(
                            if (confirmed) MaterialTheme.colorScheme.primaryContainer
                            else MaterialTheme.colorScheme.surfaceVariant,
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        ('A' + i).toString(),
                        color = if (confirmed) MaterialTheme.colorScheme.onPrimaryContainer
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
                Spacer(Modifier.width(12.dp))
                if (selecting) {
                    // "지금 설정 중" 라이브 펄스 닷 — 정적 말줄임표("선택 중...") 대체(사용자 피드백).
                    val pulse by rememberInfiniteTransition(label = "nowPulse").animateFloat(
                        initialValue = 0.25f,
                        targetValue = 1f,
                        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
                        label = "nowPulseAlpha",
                    )
                    Box(
                        Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(LgTeal.copy(alpha = pulse)),
                    )
                    Spacer(Modifier.width(6.dp))
                }
                Text(
                    label,
                    modifier = Modifier.weight(1f),
                    color = when {
                        selecting -> LgTeal
                        confirmed -> MaterialTheme.colorScheme.onSurface
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (confirmed || selecting) FontWeight.SemiBold else FontWeight.Normal,
                )
                if (confirmed) {
                    // 터치 타깃 확대(18dp→40dp) + contentDescription(접근성).
                    IconButton(onClick = { onRemove(i) }, modifier = Modifier.size(40.dp)) {
                        Icon(
                            Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cdRemoveGame),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}



/** 즉시 구매 다이얼로그 — InstantState별 확인/게임수선택/진행/결과/에러. */
@Composable
fun InstantPurchaseDialogs(state: InstantState, vm: NumberViewModel) {
    when (state) {
        is InstantState.ConfirmingFirst -> AlertDialog(
            onDismissRequest = { vm.dismissInstant() },
            title = { Text(stringResource(R.string.instantConfirmTitle)) },
            text = {
                Text(
                    stringResource(
                        R.string.instantConfirmBody,
                        state.round, state.games, formatNumber(state.games * 1000),
                    ),
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.confirmFirst() }) { Text(stringResource(R.string.buttonConfirm)) }
            },
            dismissButton = {
                TextButton(onClick = { vm.dismissInstant() }) { Text(stringResource(R.string.buttonCancel)) }
            },
        )
        is InstantState.PickingExtra -> {
            var games by remember { mutableIntStateOf(1) }
            AlertDialog(
                onDismissRequest = { vm.dismissInstant() },
                title = { Text(stringResource(R.string.extraPickTitle)) },
                text = {
                    Column {
                        Text(stringResource(R.string.extraPickBody), style = MaterialTheme.typography.bodySmall)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            (1..5).forEach { n ->
                                FilterChip(selected = games == n, onClick = { games = n }, label = { Text("$n") })
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text(
                            stringResource(
                                R.string.instantConfirmBody,
                                state.round, games, formatNumber(games * 1000),
                            ),
                        )
                    }
                },
                confirmButton = {
                    TextButton(onClick = { vm.confirmExtra(games) }) { Text(stringResource(R.string.buttonConfirm)) }
                },
                dismissButton = {
                    TextButton(onClick = { vm.dismissInstant() }) { Text(stringResource(R.string.buttonCancel)) }
                },
            )
        }
        is InstantState.InProgress -> AlertDialog(
            onDismissRequest = {},                                  // 진행 중 닫기 금지
            title = { Text(stringResource(R.string.instantConfirmTitle)) },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(R.string.instantInProgress))
                }
            },
            confirmButton = {},
        )
        is InstantState.Success -> AlertDialog(
            onDismissRequest = { vm.dismissInstant() },
            title = { Text(stringResource(R.string.instantSuccessTitle)) },
            text = {
                Column {
                    Text(stringResource(R.string.instantSuccessBody, state.result.round, state.result.totalGames))
                    Spacer(Modifier.height(12.dp))
                    state.result.numbers.forEach { game ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(vertical = 2.dp),
                        ) {
                            game.forEach { n -> LottoBall(n, size = 28.dp) }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.dismissInstant() }) { Text(stringResource(R.string.buttonConfirm)) }
            },
        )
        is InstantState.AlreadyPurchased -> InstantNoticeDialog(
            title = stringResource(R.string.instantConfirmTitle),
            text = stringResource(R.string.instantAlreadyPurchased),
            onDismiss = { vm.dismissInstant() },
        )
        is InstantState.SaleClosed -> InstantNoticeDialog(
            title = stringResource(R.string.instantConfirmTitle),
            text = stringResource(R.string.instantNotSaleTime),
            onDismiss = { vm.dismissInstant() },
        )
        is InstantState.RoundChanged -> InstantNoticeDialog(
            title = stringResource(R.string.instantConfirmTitle),
            text = stringResource(R.string.instantRoundChanged),
            onDismiss = { vm.dismissInstant() },
        )
        is InstantState.Error -> InstantNoticeDialog(
            title = stringResource(R.string.instantErrorTitle),
            text = if (state.unknown) stringResource(R.string.instantUnknownResult)
            else state.message ?: stringResource(R.string.instantErrorFallback),
            onDismiss = { vm.dismissInstant() },
        )
        // 저장 슬롯 읽기 실패 — 미설정(NeedsSetup 스낵바)과 구분되는 안내(crosscheck R2).
        is InstantState.StoreError -> InstantNoticeDialog(
            title = stringResource(R.string.instantErrorTitle),
            text = stringResource(R.string.instantStoreError),
            onDismiss = { vm.dismissInstant() },
        )
        InstantState.Idle, InstantState.NeedsSetup -> Unit
    }
}

/** 공지성 다이얼로그 공통 스켈레톤(제목·본문·확인 버튼) — 상태별 문구만 다르다. */
@Composable
private fun InstantNoticeDialog(title: String, text: String, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.buttonConfirm)) }
        },
    )
}

/** 스마트 번호 추천 다이얼로그 */
@Composable
private fun SmartGeneratorDialog(
    currentSlot: Int,
    vm: NumberViewModel,
    onDismiss: () -> Unit,
    onApplyCurrent: (List<Int>) -> Unit,
) {
    val context = LocalContext.current
    val isHistoryLoading by vm.isHistoryLoading.collectAsState()
    // 영속 저장된 사용자 필터링 조건을 초기값으로 복원
    val savedFilterSettings by vm.smartFilterSettings.collectAsState()

    var selectedStrategyType by remember { mutableStateOf(StrategyType.BALANCED) }
    var minSumFilter by remember { mutableIntStateOf(savedFilterSettings.minSum) }
    var maxSumFilter by remember { mutableIntStateOf(savedFilterSettings.maxSum) }
    var maxConsecutiveFilter by remember { mutableIntStateOf(savedFilterSettings.maxConsecutive) }
    var maxSameLastDigitFilter by remember { mutableIntStateOf(savedFilterSettings.maxSameLastDigit) }
    var minMissingDecadesFilter by remember { mutableIntStateOf(savedFilterSettings.minMissingDecades) }

    /** 변경된 필터링 조건을 SecureStore에 즉시 영속 저장 (추천 팝업·자동구매·즉시구매 공용). */
    fun saveFilters(
        minSum: Int = minSumFilter,
        maxSum: Int = maxSumFilter,
        maxConsecutive: Int = maxConsecutiveFilter,
        maxSameLastDigit: Int = maxSameLastDigitFilter,
        minMissingDecades: Int = minMissingDecadesFilter,
    ) {
        vm.updateSmartFilterSettings(
            SmartFilterSettings(
                minSum = minSum,
                maxSum = maxSum,
                maxConsecutive = maxConsecutive,
                maxSameLastDigit = maxSameLastDigit,
                minMissingDecades = minMissingDecades,
            ),
        )
    }

    val currentStrategy = remember(
        selectedStrategyType,
        minSumFilter,
        maxSumFilter,
        maxConsecutiveFilter,
        maxSameLastDigitFilter,
        minMissingDecadesFilter,
    ) {
        val base = when (selectedStrategyType) {
            StrategyType.BALANCED -> LottoStrategy.BALANCED
            StrategyType.HOT_FOCUS -> LottoStrategy.HOT_FOCUS
            StrategyType.COLD_FOCUS -> LottoStrategy.COLD_FOCUS
        }
        SmartFilterSettings(
            minSum = minSumFilter,
            maxSum = maxSumFilter,
            maxConsecutive = maxConsecutiveFilter,
            maxSameLastDigit = maxSameLastDigitFilter,
            minMissingDecades = minMissingDecadesFilter,
        ).applyTo(base)
    }

    var generatedNumbers by remember { mutableStateOf(vm.generateSmartNumbers(context, currentStrategy)) }
    var isGuideExpanded by remember { mutableStateOf(false) }
    val dialogScrollState = rememberScrollState()

    // 상세 필터 카드가 펼쳐지는 동안 늘어나는 maxValue를 프레임 단위로 추적해 맨 아래까지 부드럽게 스크롤
    LaunchedEffect(isGuideExpanded) {
        if (isGuideExpanded) {
            dialogScrollState.scroll {
                val startNanos = withFrameNanos { it }
                var prevNanos = startNanos
                var lastMax = dialogScrollState.maxValue
                var lastMaxChangeNanos = startNanos
                while (true) {
                    val nowNanos = withFrameNanos { it }
                    val dt = ((nowNanos - prevNanos) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                    prevNanos = nowNanos

                    val currentMax = dialogScrollState.maxValue
                    if (currentMax != lastMax) {
                        lastMax = currentMax
                        lastMaxChangeNanos = nowNanos
                    }

                    val diff = currentMax - dialogScrollState.value.toFloat()
                    if (diff > 0.5f) {
                        val factor = (1f - exp(-12f * dt)).coerceIn(0f, 1f)
                        val step = (diff * factor).coerceAtLeast(1f).coerceAtMost(diff)
                        scrollBy(step)
                    }

                    val elapsedMs = (nowNanos - startNanos) / 1_000_000L
                    val settledMs = (nowNanos - lastMaxChangeNanos) / 1_000_000L
                    if ((elapsedMs >= 350L && settledMs >= 150L && diff <= 1.5f) || elapsedMs >= 1100L) {
                        val remaining = dialogScrollState.maxValue - dialogScrollState.value.toFloat()
                        if (remaining > 0f) scrollBy(remaining)
                        break
                    }
                }
            }
        }
    }

    LaunchedEffect(isHistoryLoading) {
        if (!isHistoryLoading) {
            generatedNumbers = vm.generateSmartNumbers(context, currentStrategy)
        }
    }

    fun regenerate() {
        generatedNumbers = vm.generateSmartNumbers(context, currentStrategy)
    }

    val analysis = remember(isHistoryLoading, selectedStrategyType, context) {
        vm.getFrequencyAnalysis(context, recentCount = 100)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 460.dp)
                .padding(horizontal = 12.dp, vertical = 20.dp),
            shape = AlertDialogDefaults.shape,
            color = AlertDialogDefaults.containerColor,
            tonalElevation = AlertDialogDefaults.TonalElevation,
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 18.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = LgTeal,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        stringResource(R.string.smartGeneratorTitle),
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
                        color = AlertDialogDefaults.titleContentColor,
                    )
                }
                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                ) {
                    if (isHistoryLoading || analysis.totalRounds == 0) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(36.dp), strokeWidth = 3.dp)
                            Spacer(Modifier.height(16.dp))
                            Text(
                                stringResource(R.string.winningHistoryLoading),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Column(modifier = Modifier.verticalScroll(dialogScrollState)) {

                            // 📊 분석 회차 기준 표기 및 최다 출현 번호 요약
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                            Text(
                                stringResource(R.string.smartHistoryRange, analysis.minRound, analysis.maxRound),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                stringResource(R.string.smartGeneratorSubtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Spacer(Modifier.height(12.dp))

                // 전략 선택 칩 (Column 세로 정렬 - 버튼 크기 확대 및 간격 축소)
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    FilterChip(
                        selected = selectedStrategyType == StrategyType.BALANCED,
                        onClick = {
                            selectedStrategyType = StrategyType.BALANCED
                            regenerate()
                        },
                        label = {
                            Text(
                                stringResource(R.string.smartStrategyBalanced),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    )
                    FilterChip(
                        selected = selectedStrategyType == StrategyType.HOT_FOCUS,
                        onClick = {
                            selectedStrategyType = StrategyType.HOT_FOCUS
                            regenerate()
                        },
                        label = {
                            Text(
                                stringResource(R.string.smartStrategyHot),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    )
                    FilterChip(
                        selected = selectedStrategyType == StrategyType.COLD_FOCUS,
                        onClick = {
                            selectedStrategyType = StrategyType.COLD_FOCUS
                            regenerate()
                        },
                        label = {
                            Text(
                                stringResource(R.string.smartStrategyCold),
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.bodyMedium,
                            )
                        },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp),
                    )
                }
                Spacer(Modifier.height(12.dp))

                // 번호 추천 표시
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                ) {
                    generatedNumbers.forEach { n ->
                        LottoBall(n = n, size = 36.dp, modifier = Modifier.padding(horizontal = 2.dp))
                    }
                }
                Spacer(Modifier.height(8.dp))

                // 통계 요약 칩 (검증 결과 표시)
                val analysis = remember(generatedNumbers) { SmartNumberGenerator.analyze(generatedNumbers) }
                val analysisLabels = lottoAnalysisLabels(analysis)

                CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides 0.dp) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        analysisLabels.forEach { label ->
                            AssistChip(
                                onClick = {},
                                label = {
                                    Text(
                                        label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))

                // 💡 번호 구성 안내 (선택된 전략: 균형 / 자주 나온 번호 / 장기 미출현 근거)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.smartFilterNumberComposition),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = when (selectedStrategyType) {
                            StrategyType.BALANCED -> stringResource(R.string.smartStrategyMixBalanced)
                            StrategyType.HOT_FOCUS -> stringResource(R.string.smartStrategyMixHot)
                            StrategyType.COLD_FOCUS -> stringResource(R.string.smartStrategyMixCold)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                }
                Spacer(Modifier.height(8.dp))

                // ⚙️ 통계 필터링 조건 설정 카드 (접었다 펼치기 가능)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { isGuideExpanded = !isGuideExpanded },
                ) {
                    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    Icons.Rounded.Tune,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    stringResource(R.string.smartGuideTitle),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            Icon(
                                imageVector = if (isGuideExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = if (isGuideExpanded) "접기" else "펼치기",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp),
                            )
                        }

                        AnimatedVisibility(
                            visible = isGuideExpanded,
                            enter = expandVertically() + fadeIn(),
                            exit = shrinkVertically() + fadeOut(),
                        ) {
                            Column {
                                Spacer(Modifier.height(8.dp))
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                Spacer(Modifier.height(10.dp))

                                // 1. 총합 범위 (이중 슬라이더)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterSumRange),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        "$minSumFilter ~ $maxSumFilter",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary,
                                    )
                                }
                                val startInteractionSource = remember { MutableInteractionSource() }
                                val endInteractionSource = remember { MutableInteractionSource() }
                                val sliderColors = SliderDefaults.colors(
                                    thumbColor = MaterialTheme.colorScheme.primary,
                                    activeTrackColor = MaterialTheme.colorScheme.primary,
                                    inactiveTrackColor = MaterialTheme.colorScheme.outlineVariant,
                                )
                                RangeSlider(
                                    value = minSumFilter.toFloat()..maxSumFilter.toFloat(),
                                    onValueChange = { range ->
                                        val start = range.start.roundToInt()
                                        val end = range.endInclusive.roundToInt()
                                        if (end - start >= 20) {
                                            minSumFilter = start
                                            maxSumFilter = end
                                        }
                                    },
                                    onValueChangeFinished = { saveFilters() },
                                    valueRange = 110f..180f,
                                    steps = 69, // 110부터 180까지 1단위 (총 71개 정수 중 내부 step 69개)
                                    colors = sliderColors,
                                    startInteractionSource = startInteractionSource,
                                    endInteractionSource = endInteractionSource,
                                    startThumb = { CircularSliderThumb(startInteractionSource) },
                                    endThumb = { CircularSliderThumb(endInteractionSource) },
                                    track = { rangeSliderState ->
                                        SliderDefaults.Track(
                                            rangeSliderState = rangeSliderState,
                                            colors = sliderColors,
                                            modifier = Modifier.height(6.dp),
                                            drawStopIndicator = null,
                                            drawTick = { _, _ -> },
                                            thumbTrackGapSize = 0.dp,
                                            trackInsideCornerSize = 0.dp,
                                        )
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                )

                                Spacer(Modifier.height(6.dp))

                                // 2. 연속 번호 선택 (2이하 또는 3이하)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterConsecutive),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = maxConsecutiveFilter == 2,
                                            onClick = {
                                                maxConsecutiveFilter = 2
                                                saveFilters(maxConsecutive = 2)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterConsecutiveOption2),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                        FilterChip(
                                            selected = maxConsecutiveFilter == 3,
                                            onClick = {
                                                maxConsecutiveFilter = 3
                                                saveFilters(maxConsecutive = 3)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterConsecutiveOption3),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                // 3. 동일 끝수 선택 (2이하 또는 3이하)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterLastDigit),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = maxSameLastDigitFilter == 2,
                                            onClick = {
                                                maxSameLastDigitFilter = 2
                                                saveFilters(maxSameLastDigit = 2)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterLastDigitOption2),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                        FilterChip(
                                            selected = maxSameLastDigitFilter == 3,
                                            onClick = {
                                                maxSameLastDigitFilter = 3
                                                saveFilters(maxSameLastDigit = 3)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterLastDigitOption3),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                    }
                                }

                                Spacer(Modifier.height(6.dp))

                                // 4. 전멸 구간 선택 (0~2 또는 1~2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterMissingDecades),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilterChip(
                                            selected = minMissingDecadesFilter == 0,
                                            onClick = {
                                                minMissingDecadesFilter = 0
                                                saveFilters(minMissingDecades = 0)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterMissingDecadesOption0To2),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                        FilterChip(
                                            selected = minMissingDecadesFilter == 1,
                                            onClick = {
                                                minMissingDecadesFilter = 1
                                                saveFilters(minMissingDecades = 1)
                                            },
                                            label = {
                                                Text(
                                                    stringResource(R.string.smartFilterMissingDecadesOption1To2),
                                                    style = MaterialTheme.typography.labelSmall,
                                                )
                                            },
                                        )
                                    }
                                }

                                Spacer(Modifier.height(10.dp))

                                // 5. 저고 비율 (고정 유지)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterHighLow),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        stringResource(R.string.smartFilterHighLowDesc),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                // 6. 홀짝 비율 (고정 유지)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        stringResource(R.string.smartFilterOddEven),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        stringResource(R.string.smartFilterOddEvenDesc),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }

                                Spacer(Modifier.height(6.dp))

                                // 기본값 복원 버튼
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                ) {
                                    TextButton(
                                        onClick = {
                                            val defaults = SmartFilterSettings.DEFAULT
                                            minSumFilter = defaults.minSum
                                            maxSumFilter = defaults.maxSum
                                            maxConsecutiveFilter = defaults.maxConsecutive
                                            maxSameLastDigitFilter = defaults.maxSameLastDigit
                                            minMissingDecadesFilter = defaults.minMissingDecades
                                            saveFilters(
                                                defaults.minSum,
                                                defaults.maxSum,
                                                defaults.maxConsecutive,
                                                defaults.maxSameLastDigit,
                                                defaults.minMissingDecades,
                                            )
                                        },
                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    ) {
                                        Icon(
                                            Icons.Rounded.RestartAlt,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            stringResource(R.string.smartFilterResetDefaults),
                                            style = MaterialTheme.typography.labelSmall,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))

                // 다시 생성
                OutlinedButton(
                    onClick = { regenerate() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(stringResource(R.string.smartGenerateNew), fontWeight = FontWeight.Bold)
                }
                    }
                }
                }

                Spacer(Modifier.height(14.dp))

                if (isHistoryLoading || analysis.totalRounds == 0) {
                    TextButton(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(stringResource(R.string.buttonCancel))
                    }
                } else {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Button(
                            onClick = { onApplyCurrent(generatedNumbers) },
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                stringResource(R.string.smartApplyCurrentSlot, ('A' + currentSlot).toString()),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(stringResource(R.string.buttonCancel))
                        }
                    }
                }
            }
        }
    }
}

/** 원형 슬라이더 핸들 — 드래그·프레스 시 살짝 커지는 Lucky Gloss 스타일 원형 썸. */
@Composable
private fun CircularSliderThumb(interactionSource: MutableInteractionSource) {
    val isPressed by interactionSource.collectIsPressedAsState()
    val isDragged by interactionSource.collectIsDraggedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed || isDragged) 1.15f else 1f,
        animationSpec = MotionSpecs.bouncy(),
        label = "sliderThumbScale",
    )
    Box(
        modifier = Modifier
            .size(22.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(3.dp, CircleShape)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary)
            .border(2.5.dp, MaterialTheme.colorScheme.surfaceContainerLowest, CircleShape),
    )
}
