package com.colourmaster.shahid.free.game.ui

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
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.colourmaster.shahid.free.core.designsystem.LocalAppSettings
import com.colourmaster.shahid.free.core.designsystem.LocalThemeTokens
import com.colourmaster.shahid.free.game.engine.BallSortEngine
import com.colourmaster.shahid.free.game.models.BallItem
import com.colourmaster.shahid.free.game.models.GameState
import kotlin.math.roundToInt

@Composable
fun GameBoard(
    gameState: GameState,
    invalidShakeTubeIndex: Int?,
    invalidShakeCounter: Int,
    onTubeTap: (Int) -> Unit,
    onDragMove: (fromIndex: Int, toIndex: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val tokens = LocalThemeTokens.current
    val settings = LocalAppSettings.current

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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        Color(tokens.boardBackgroundStart),
                        Color(tokens.boardBackgroundEnd)
                    )
                )
            )
            .onGloballyPositioned { coords ->
                val b = coords.boundsInRoot()
                boardOrigin = Offset(b.left, b.top)
            }
            .then(
                if (settings.dragAndDropEnabled) {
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
                    .size(44.dp)
            )
        }
    }
}
