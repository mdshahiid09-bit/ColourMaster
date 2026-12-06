package com.colourmaster.shahid.free.game.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.GameState
import com.colourmaster.shahid.free.game.models.GameStatus
import kotlin.math.roundToInt

private data class ActiveFlight(
    val fromIndex: Int,
    val toIndex: Int,
    val ball: BallItem,
    val startPos: Offset,
    val peakControl: Offset,
    val endPos: Offset
)

@Composable
fun GameBoard(
    gameState: GameState,
    invalidShakeTubeIndex: Int?,
    invalidShakeCounter: Int,
    onTubeTap: (Int) -> Unit,
    onDragMove: (fromIndex: Int, toIndex: Int) -> Unit,
    onBallLanded: (isTubeComplete: Boolean) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current
    val density = LocalDensity.current

    val validDestinations = remember(gameState.selectedTubeIndex, gameState.tubes, settings.showValidDestinations) {
        val sel = gameState.selectedTubeIndex
        if (sel != null && settings.showValidDestinations) {
            BallSortEngine.validDestinationsFor(gameState, sel)
        } else {
            emptySet()
        }
    }

    val tubeBounds = remember { mutableStateMapOf<Int, Rect>() }
    var draggingFromIndex by remember { mutableStateOf<Int?>(null) }
    var draggingBall by remember { mutableStateOf<BallItem?>(null) }
    var dragPosition by remember { mutableStateOf(Offset.Zero) }
    var boardOrigin by remember { mutableStateOf(Offset.Zero) }

    // Fluid Ball Transfer & Burst FX state
    var previousMovesCount by remember(gameState.levelConfig.levelId, gameState.levelConfig.mode) {
        mutableIntStateOf(gameState.movesCount)
    }
    var activeFlight by remember { mutableStateOf<ActiveFlight?>(null) }
    val flightProgress = remember { Animatable(0f) }
    var landedTubeIndex by remember { mutableStateOf<Int?>(null) }
    var landedPulseCounter by remember { mutableIntStateOf(0) }
    var activeBurst by remember { mutableStateOf<BurstRequest?>(null) }
    var burstCounter by remember { mutableIntStateOf(0) }

    val ballPxHalf = with(density) { 21.dp.toPx() }

    LaunchedEffect(gameState.movesCount, gameState.lastMove) {
        val move = gameState.lastMove
        if (gameState.movesCount <= previousMovesCount) {
            activeFlight = null
        }
        if (gameState.movesCount > previousMovesCount && move != null && !settings.reducedMotion) {
            val fromRect = tubeBounds[move.fromTubeIndex]
            val toRect = tubeBounds[move.toTubeIndex]
            if (fromRect != null && toRect != null) {
                val startX = fromRect.center.x - boardOrigin.x - ballPxHalf
                val startY = fromRect.top - boardOrigin.y - ballPxHalf * 0.4f
                val destBallsCount = gameState.tubes.getOrNull(move.toTubeIndex)?.balls?.size ?: 1
                val slotFraction = (1f - (destBallsCount.toFloat() / 4.8f)).coerceIn(0.18f, 0.85f)
                val endX = toRect.center.x - boardOrigin.x - ballPxHalf
                val endY = (toRect.top + toRect.height * slotFraction) - boardOrigin.y - ballPxHalf

                val ctrlX = (startX + endX) / 2f
                val ctrlY = minOf(startY, endY) - with(density) { 52.dp.toPx() }

                activeFlight = ActiveFlight(
                    fromIndex = move.fromTubeIndex,
                    toIndex = move.toTubeIndex,
                    ball = BallItem(move.movedColorId),
                    startPos = Offset(startX, startY),
                    peakControl = Offset(ctrlX, ctrlY),
                    endPos = Offset(endX, endY)
                )
                val dur = (240 / settings.animationSpeedMultiplier.coerceIn(0.5f, 2.0f)).toInt().coerceIn(120, 420)
                flightProgress.snapTo(0f)
                flightProgress.animateTo(1f, tween(durationMillis = dur, easing = FastOutSlowInEasing))
                activeFlight = null

                landedTubeIndex = move.toTubeIndex
                landedPulseCounter++

                val isCompleted = BallSortEngine.isTubeComplete(gameState.tubes, move.toTubeIndex)
                onBallLanded(isCompleted)
                val ballColor = Color(tokens.ballColors[move.movedColorId.mod(tokens.ballColors.size)])
                burstCounter++
                activeBurst = BurstRequest(
                    id = burstCounter,
                    origin = Offset(endX + ballPxHalf, endY + ballPxHalf),
                    color = if (isCompleted) Color(0xFF06D6A0) else ballColor,
                    isLarge = isCompleted
                )
            }
        }
        previousMovesCount = gameState.movesCount
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(26.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(tokens.boardBackgroundStart).copy(alpha = 0.92f),
                        Color(tokens.boardBackgroundEnd).copy(alpha = 0.92f)
                    )
                )
            )
            .onGloballyPositioned { coords ->
                val b = coords.boundsInRoot()
                boardOrigin = Offset(b.left, b.top)
            }
            .then(
                if (settings.dragAndDropEnabled && gameState.status == GameStatus.PLAYING) {
                    Modifier.pointerInput(gameState.tubes, gameState.status) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                val rootOffset = boardOrigin + startOffset
                                val hitEntry = tubeBounds.entries.firstOrNull { it.value.contains(rootOffset) }
                                val idx = hitEntry?.key
                                if (idx != null) {
                                    val top = gameState.tubes.getOrNull(idx)?.topBall
                                    if (top != null && !top.isHidden) {
                                        draggingFromIndex = idx
                                        draggingBall = top
                                        dragPosition = startOffset
                                    }
                                }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                dragPosition += dragAmount
                            },
                            onDragEnd = {
                                val fromIdx = draggingFromIndex
                                if (fromIdx != null) {
                                    val rootDrop = boardOrigin + dragPosition
                                    val targetEntry = tubeBounds.entries.firstOrNull { it.value.contains(rootDrop) }
                                    val toIdx = targetEntry?.key
                                    if (toIdx != null && toIdx != fromIdx) {
                                        onDragMove(fromIdx, toIdx)
                                    }
                                }
                                draggingFromIndex = null
                                draggingBall = null
                            },
                            onDragCancel = {
                                draggingFromIndex = null
                                draggingBall = null
                            }
                        )
                    }
                } else {
                    Modifier
                }
            )
            .padding(horizontal = 10.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        val totalTubes = gameState.tubes.size
        val firstRowCount = if (totalTubes <= 5) totalTubes else (totalTubes + 1) / 2
        val maxCols = maxOf(firstRowCount, totalTubes - firstRowCount).coerceAtLeast(1)

        val availableW = maxWidth - 20.dp
        val spacing = 10.dp
        val computedTubeW = ((availableW - spacing * (maxCols - 1)) / maxCols).coerceIn(38.dp, 62.dp)
        val computedTubeH = (computedTubeW * 3.15f).coerceIn(124.dp, 188.dp)
        val computedBallSize = (computedTubeW - 14.dp).coerceAtLeast(24.dp)

        val firstRow = gameState.tubes.take(firstRowCount)
        val secondRow = gameState.tubes.drop(firstRowCount)

        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceEvenly,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                verticalAlignment = Alignment.Bottom
            ) {
                firstRow.forEachIndexed { idx, tube ->
                    val globalIdx = idx
                    TubeItem(
                        tube = tube,
                        isSelected = gameState.selectedTubeIndex == globalIdx,
                        isValidDestination = globalIdx in validDestinations,
                        isHintSource = gameState.hintedMove?.fromTubeIndex == globalIdx,
                        isHintDest = gameState.hintedMove?.toTubeIndex == globalIdx,
                        isComplete = BallSortEngine.isTubeComplete(gameState.tubes, globalIdx),
                        hideTopBall = activeFlight?.toIndex == globalIdx,
                        landedPulseTrigger = if (landedTubeIndex == globalIdx) landedPulseCounter else 0,
                        invalidShakeTrigger = if (invalidShakeTubeIndex == globalIdx) invalidShakeCounter else 0,
                        tubeWidth = computedTubeW,
                        tubeHeight = computedTubeH,
                        onTap = { onTubeTap(globalIdx) },
                        modifier = Modifier.onGloballyPositioned { coords ->
                            tubeBounds[globalIdx] = coords.boundsInRoot()
                        }
                    )
                }
            }

            if (secondRow.isNotEmpty()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(spacing, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.Bottom
                ) {
                    secondRow.forEachIndexed { idx, tube ->
                        val globalIdx = firstRowCount + idx
                        TubeItem(
                            tube = tube,
                            isSelected = gameState.selectedTubeIndex == globalIdx,
                            isValidDestination = globalIdx in validDestinations,
                            isHintSource = gameState.hintedMove?.fromTubeIndex == globalIdx,
                            isHintDest = gameState.hintedMove?.toTubeIndex == globalIdx,
                            isComplete = BallSortEngine.isTubeComplete(gameState.tubes, globalIdx),
                            hideTopBall = activeFlight?.toIndex == globalIdx,
                            landedPulseTrigger = if (landedTubeIndex == globalIdx) landedPulseCounter else 0,
                            invalidShakeTrigger = if (invalidShakeTubeIndex == globalIdx) invalidShakeCounter else 0,
                            tubeWidth = computedTubeW,
                            tubeHeight = computedTubeH,
                            onTap = { onTubeTap(globalIdx) },
                            modifier = Modifier.onGloballyPositioned { coords ->
                                tubeBounds[globalIdx] = coords.boundsInRoot()
                            }
                        )
                    }
                }
            }
        }

        // Fluid Arc-Pouring Flying Ball Overlay
        val flight = activeFlight
        if (flight != null) {
            val t = flightProgress.value
            val oneMinusT = 1f - t
            val x = oneMinusT * oneMinusT * flight.startPos.x +
                2f * oneMinusT * t * flight.peakControl.x +
                t * t * flight.endPos.x
            val y = oneMinusT * oneMinusT * flight.startPos.y +
                2f * oneMinusT * t * flight.peakControl.y +
                t * t * flight.endPos.y
            BallGraphic(
                ball = flight.ball,
                ballColors = tokens.ballColors,
                skin = settings.selectedBallSkin,
                showPattern = settings.ballPatternsEnabled,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                    .size(computedBallSize)
            )
        }

        // Particle Burst Overlay on ball landing & tube completion
        BoardBurstOverlay(burst = activeBurst)

        // Floating dragged ball overlay
        val activeDragBall = draggingBall
        if (activeDragBall != null) {
            BallGraphic(
                ball = activeDragBall,
                ballColors = tokens.ballColors,
                skin = settings.selectedBallSkin,
                showPattern = settings.ballPatternsEnabled,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .offset {
                        IntOffset(
                            (dragPosition.x - 24f).roundToInt(),
                            (dragPosition.y - 24f).roundToInt()
                        )
                    }
                    .size(computedBallSize * 1.06f)
            )
        }
    }
}
