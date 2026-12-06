package com.glassblast.app.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.glassblast.app.GameController
import com.glassblast.app.engine.GRID_SIZE
import com.glassblast.app.engine.canPlacePiece
import com.glassblast.app.engine.countVaultRemainingTargets
import com.glassblast.app.engine.previewCascadeMatches
import com.glassblast.app.engine.previewPlacementClears
import com.glassblast.app.model.BannerTone
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.ComboBanner
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GamePhase
import com.glassblast.app.model.GlassColor
import com.glassblast.app.model.ThemeMode
import com.glassblast.app.model.TrayPiece
import com.glassblast.app.ui.BoardShape
import com.glassblast.app.ui.CellShape
import com.glassblast.app.ui.ChipShape
import com.glassblast.app.ui.ControlShape
import com.glassblast.app.ui.GLASS_MATERIALS
import com.glassblast.app.ui.GameIconButton
import com.glassblast.app.ui.GameButtonVariant
import com.glassblast.app.ui.GridWellShape
import com.glassblast.app.ui.PanelShape
import com.glassblast.app.ui.Radii
import com.glassblast.app.ui.GlassBlock
import com.glassblast.app.ui.GlassBottleToken
import com.glassblast.app.ui.IconGlyph
import com.glassblast.app.ui.Icons
import com.glassblast.app.ui.LocalPalette
import com.glassblast.app.ui.ObstacleTile
import com.glassblast.app.ui.RainbowBombTile
import com.glassblast.app.ui.SansFont
import com.glassblast.app.ui.DisplayFont
import com.glassblast.app.ui.MonoFont
import com.glassblast.app.audio.soundEngine
import kotlin.math.floor
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min

private data class DragState(
    val piece: TrayPiece,
    val pointerX: Float,
    val pointerY: Float,
    val startX: Float,
    val startY: Float,
    val hasMoved: Boolean,
)

private data class GhostPlacement(
    val piece: TrayPiece,
    val row: Int,
    val col: Int,
    val valid: Boolean,
)

@Composable
fun GameStage(
    controller: GameController,
    onPause: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
) {
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.toFloat()
    val screenHeight = configuration.screenHeightDp.toFloat()

    val compactHeight = screenHeight < 700f
    val desktop = screenWidth >= 768f && screenHeight >= 760f

    val hudHeight = if (compactHeight) 58f else 66f
    val trayHeight = if (compactHeight) 104f else if (desktop) 128f else 114f
    val verticalSlack = if (compactHeight) 14f else 24f
    val horizontalGutter = if (screenWidth < 460f) 12f else 28f

    val maxAvailW = floor(screenWidth - horizontalGutter)
    val maxAvailH = floor(screenHeight - hudHeight - trayHeight - verticalSlack)
    val maxCap = if (desktop) 520f else 480f

    val boardSize = max(260f, min(min(maxAvailW, maxAvailH), maxCap))
    val framePad = max(6f, floor(boardSize * 0.022f + 0.5f))
    val innerSize = boardSize - framePad * 2f
    val cellGap = max(2f, floor(innerSize * 0.009f + 0.5f))
    val cellSize = (boardSize - framePad * 2f) / GRID_SIZE

    var drag by remember { mutableStateOf<DragState?>(null) }

    val mode = controller.mode
    val feverActive = mode == GameMode.BLITZ && controller.feverTimeLeft > 0
    val vaultRemaining = if (mode == GameMode.VAULT) countVaultRemainingTargets(controller.grid) else 0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.safeDrawing),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        TopHud(
            score = controller.score,
            bestScore = controller.activeBestScore,
            mode = mode,
            level = controller.level,
            bottlesCollectedInLevel = controller.bottlesCollectedInLevel,
            bottleGoal = controller.bottleGoal,
            levelBottleColors = controller.levelBottleColors,
            timeLeft = controller.timeLeft,
            feverTimeLeft = controller.feverTimeLeft,
            feverCharge = controller.feverCharge,
            movesLeft = controller.movesLeft,
            vaultRemainingTargets = vaultRemaining,
            vaultTotalTargets = controller.vaultTotalTargets,
            alchemyQuotas = controller.alchemyQuotas,
            streak = controller.streak,
            hammerCount = controller.hammerCount,
            hammerCharge = controller.hammerCharge,
            hammerMode = controller.hammerMode,
            theme = controller.settings.theme,
            soundEnabled = controller.settings.soundEnabled,
            onToggleHammer = { controller.toggleHammer() },
            onToggleTheme = onToggleTheme,
            onToggleSound = onToggleSound,
            onPause = onPause,
        )

        Box(
            Modifier.weight(1f).fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            val ghost = computeGhost(controller, drag, boardSize, cellSize)
            val previewRows = mutableListOf<Int>()
            val previewCols = mutableListOf<Int>()
            val alchemyPreview = mutableSetOf<String>()

            if (ghost != null && ghost.valid) {
                if (mode == GameMode.ALCHEMY) {
                    alchemyPreview.addAll(
                        previewCascadeMatches(controller.grid, ghost.piece, ghost.row, ghost.col),
                    )
                } else {
                    val preview = previewPlacementClears(
                        controller.grid,
                        ghost.piece,
                        ghost.row,
                        ghost.col,
                    )
                    previewRows.addAll(preview.rowsToClear)
                    previewCols.addAll(preview.colsToClear)
                }
            }

            GameBoardView(
                controller = controller,
                boardSize = boardSize,
                framePad = framePad,
                cellGap = cellGap,
                ghost = ghost,
                previewRows = previewRows,
                previewCols = previewCols,
                alchemyPreview = alchemyPreview,
                hammerMode = controller.hammerMode,
                feverActive = feverActive,
                onCellClick = { row, col -> controller.handleCellTap(row, col) },
            )
        }

        PieceTrayView(
            controller = controller,
            trayHeight = trayHeight,
            draggingUid = if (drag?.hasMoved == true) drag?.piece?.uid else null,
            onDragStart = { piece, root ->
                controller.startDrag(piece)
                drag = DragState(
                    piece = piece,
                    pointerX = root.x,
                    pointerY = root.y,
                    startX = root.x,
                    startY = root.y,
                    hasMoved = false,
                )
            },
            onDragMove = { root ->
                drag = drag?.let { current ->
                    val moved = current.hasMoved ||
                        hypot(root.x - current.startX, root.y - current.startY) > 8f
                    current.copy(pointerX = root.x, pointerY = root.y, hasMoved = moved)
                }
            },
            onDragEnd = {
                val current = drag
                drag = null
                if (current != null) {
                    if (!current.hasMoved) {
                        controller.selectPiece(current.piece)
                    } else {
                        val target = gridTarget(controller, current, boardSize)
                        if (target != null) {
                            controller.commitPlacement(current.piece, target.first, target.second)
                        }
                    }
                }
            },
        )
    }

    // Floating full-scale dragged piece
    val activeDrag = drag
    if (activeDrag != null && activeDrag.hasMoved) {
        val piece = activeDrag.piece
        val cellPx = cellSize * 0.94f
        // Pointer and board positions are pixels while the piece is laid out in dp: convert here.
        val density = LocalDensity.current
        val pieceWidth = with(density) { (piece.shape.cols * cellPx + (piece.shape.cols - 1) * 3f).dp.toPx() }
        val pieceHeight = with(density) { (piece.shape.rows * cellPx + (piece.shape.rows - 1) * 3f).dp.toPx() }
        val lift = with(density) { (cellSize * 1.65f).dp.toPx() }

        Box(
            Modifier
                .offset {
                    IntOffset(
                        (activeDrag.pointerX - pieceWidth / 2f).toInt(),
                        (activeDrag.pointerY - lift - pieceHeight / 2f).toInt(),
                    )
                }
                .drawBehind {
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.45f),
                        topLeft = Offset(0f, 10.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx()),
                    )
                }
                .graphicsLayer {
                    scaleX = 1.04f
                    scaleY = 1.04f
                },
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(3.dp),
                horizontalAlignment = Alignment.Start,
            ) {
                for (r in 0 until piece.shape.rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (c in 0 until piece.shape.cols) {
                            val filled = piece.shape.matrix[r][c] == 1
                            Box(Modifier.size(cellPx.dp)) {
                                if (filled) {
                                    if (piece.isRainbowBomb) {
                                        RainbowBombTile()
                                    } else {
                                        GlassBlock(color = piece.colorAt(r, c))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GameBoardView(
    controller: GameController,
    boardSize: Float,
    framePad: Float,
    cellGap: Float,
    ghost: GhostPlacement?,
    previewRows: List<Int>,
    previewCols: List<Int>,
    alchemyPreview: Set<String>,
    hammerMode: Boolean,
    feverActive: Boolean,
    onCellClick: (Int, Int) -> Unit,
) {
    val palette = LocalPalette.current
    val boardShape = BoardShape
    val gridShape = GridWellShape
    val clearingCells = controller.clearingCells

    val shakeX = remember { Animatable(0f) }
    LaunchedEffect(controller.shaking) {
        if (controller.shaking) {
            shakeX.snapTo(0f)
            shakeX.animateTo(
                targetValue = 0f,
                animationSpec = keyframes {
                    durationMillis = 220
                    -4f at 44
                    4f at 88
                    -3f at 132
                    3f at 176
                    0f at 220
                },
            )
        }
    }

    val clearProgress by animateFloatAsState(
        targetValue = if (clearingCells.isEmpty()) 0f else 1f,
        animationSpec = tween(240, easing = FastOutSlowInEasing),
        label = "clear-progress",
    )

    Box(
        Modifier
            .width(boardSize.dp)
            .height(boardSize.dp),
        contentAlignment = Alignment.TopStart,
    ) {
        // Ambient rim glow behind the pedestal
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = shakeX.value
                    translationY = shakeX.value * 0.75f
                }
                .drawBehind {
                    val radius = size.minDimension * 0.72f
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = if (hammerMode) {
                                listOf(
                                    Color(0x70F472B6),
                                    Color(0x47A855F7),
                                    Color.Transparent,
                                )
                            } else if (feverActive) {
                                listOf(
                                    Color(0x73FBBF24),
                                    Color(0x40EC4899),
                                    Color.Transparent,
                                )
                            } else {
                                listOf(
                                    Color(0x3DFBBF24),
                                    Color(0x293B82F6),
                                    Color.Transparent,
                                )
                            },
                            center = Offset(size.width / 2f, size.height / 2f),
                            radius = radius,
                        ),
                        radius = radius,
                        center = Offset(size.width / 2f, size.height / 2f),
                    )
                },
        )

        // Sculpted dimensional board pedestal
        Box(
            Modifier
                .fillMaxSize()
                .onGloballyPositioned { controller.boardBounds = it.boundsInWindow() }
                .graphicsLayer {
                    translationX = shakeX.value
                    translationY = shakeX.value * 0.75f
                }
                .drawBehind {
                    val lip = 10.dp.toPx()
                    val corner = CornerRadius(Radii.board.toPx())
                    drawRoundRect(
                        color = when {
                            hammerMode -> Color(0x59581C87)
                            feverActive -> Color(0x5992400E)
                            else -> palette.boardLip
                        },
                        topLeft = Offset(0f, lip + 12.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = corner,
                    )
                    drawRoundRect(
                        color = if (feverActive) Color(0xFF92400E) else palette.boardLip,
                        topLeft = Offset(0f, lip),
                        size = Size(size.width, size.height),
                        cornerRadius = corner,
                    )
                }
                .clip(boardShape)
                .background(
                    when {
                        hammerMode -> Brush.verticalGradient(
                            listOf(Color(0xFFF472B6), Color(0xFF9333EA), Color(0xFF581C87)),
                        )
                        feverActive -> Brush.verticalGradient(
                            listOf(Color(0xFFFDE047), Color(0xFFF59E0B), Color(0xFFD97706)),
                        )
                        else -> Brush.verticalGradient(
                            listOf(
                                palette.boardOuterTop,
                                palette.boardOuterMid,
                                palette.boardOuterBottom,
                            ),
                        )
                    },
                    boardShape,
                )
                .border(
                    2.dp,
                    when {
                        hammerMode -> Color(0xFFFAE8FF)
                        feverActive -> Color(0xFFFFFBEB)
                        else -> palette.boardBevel
                    },
                    boardShape,
                )
                .padding(framePad.dp),
        ) {
            // Recessed inner crystal grid well
            Box(
                Modifier
                    .fillMaxSize()
                    .clip(gridShape)
                    .background(palette.boardInner, gridShape)
                    .padding(cellGap.dp)
                    .drawWithContent {
                        drawContent()

                        // Line / cluster clear illumination beams
                        val cellW = size.width / GRID_SIZE
                        val cellH = size.height / GRID_SIZE

                        for (r in previewRows) {
                            val top = r * cellH + 2f
                            val height = cellH - 4f
                            drawRoundRect(
                                brush = Brush.horizontalGradient(
                                    listOf(
                                        Color(0x1FFFF7A0),
                                        Color(0x6BFFEB82),
                                        Color(0x1FFFF7A0),
                                    ),
                                ),
                                topLeft = Offset(2f, top),
                                size = Size(size.width - 4f, height),
                                cornerRadius = CornerRadius(8f),
                            )
                        }

                        for (c in previewCols) {
                            val left = c * cellW + 2f
                            val width = cellW - 4f
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    listOf(
                                        Color(0x1FFFF7A0),
                                        Color(0x6BFFEB82),
                                        Color(0x1FFFF7A0),
                                    ),
                                ),
                                topLeft = Offset(left, 2f),
                                size = Size(width, size.height - 4f),
                                cornerRadius = CornerRadius(8f),
                            )
                        }
                    },
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(cellGap.dp),
                ) {
                    for (r in 0 until GRID_SIZE) {
                        Row(
                            Modifier.weight(1f).fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(cellGap.dp),
                        ) {
                            for (c in 0 until GRID_SIZE) {
                                BoardCell(
                                    controller = controller,
                                    row = r,
                                    col = c,
                                    ghost = ghost,
                                    previewRows = previewRows.toSet(),
                                    previewCols = previewCols.toSet(),
                                    alchemyPreview = alchemyPreview,
                                    clearingProgress = clearProgress,
                                    hammerMode = hammerMode,
                                    onCellClick = onCellClick,
                                )
                            }
                        }
                    }
                }

                if (hammerMode) {
                    Box(
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = 2.dp)
                            .clip(ChipShape)
                            .background(Color(0xFFFBBF24), ChipShape)
                            .border(1.dp, Color(0xFFFDE68A), ChipShape)
                            .padding(horizontal = 12.dp, vertical = 2.dp),
                    ) {
                        Text(
                            text = "TAP ANY GLASS BLOCK OR SEAL TO SMASH",
                            style = TextStyle(
                                fontFamily = SansFont,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Black,
                                letterSpacing = 0.04.em,
                                color = Color(0xFF0F172A),
                            ),
                        )
                    }
                }

                if (controller.banner != null) {
                    ComboBannerView(
                        banner = controller.banner!!,
                        modifier = Modifier.align(Alignment.TopCenter).padding(top = boardSize.dp * 0.12f),
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.BoardCell(
    controller: GameController,
    row: Int,
    col: Int,
    ghost: GhostPlacement?,
    previewRows: Set<Int>,
    previewCols: Set<Int>,
    alchemyPreview: Set<String>,
    clearingProgress: Float,
    hammerMode: Boolean,
    onCellClick: (Int, Int) -> Unit,
) {
    val palette = LocalPalette.current
    val cell = controller.grid[row][col]
    val key = "$row-$col"
    val isClearing = controller.clearingCells.contains(key)
    val isHighlightClear = previewRows.contains(row) ||
        previewCols.contains(col) ||
        alchemyPreview.contains(key)
    val isCursor = controller.selectedUid != null &&
        controller.keyboardCursor?.first == row &&
        controller.keyboardCursor?.second == col

    val ghostColor = ghostColorAt(ghost, row, col)
    val ghostIsRainbowBomb = ghost != null && ghost.piece.isRainbowBomb
    val obstacle = cell.obstacle

    val hammerValidTarget = hammerMode && (
        cell.color != null ||
            obstacle == CellObstacle.SEAL2 ||
            obstacle == CellObstacle.SEAL1 ||
            (cell.bottle != null && cell.iceLocked)
        )

    val clearScale = if (isClearing) {
        1f - 0.75f * ((clearingProgress - 0.4f) / 0.6f).coerceIn(0f, 1f)
    } else {
        1f
    }
    val clearAlpha = if (isClearing) {
        1f - ((clearingProgress - 0.4f) / 0.6f).coerceIn(0f, 1f)
    } else {
        1f
    }

    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .clip(CellShape)
            .background(palette.boardWell, CellShape)
            .border(
                1.dp,
                when {
                    hammerValidTarget -> Color(0xFFFDE047)
                    isCursor -> Color(0xFFFDE047)
                    else -> palette.boardWellEdge
                },
                CellShape,
            )
            .drawBehind {
                if (hammerValidTarget) {
                    drawRoundRect(
                        color = Color(0x40FBBF24),
                        style = Stroke(width = 2.dp.toPx()),
                        cornerRadius = CornerRadius(Radii.badge.toPx()),
                    )
                }
            }
            .pointerInput(row, col) {
                detectTapGestures { onCellClick(row, col) }
            },
    ) {
        // Recessed cell inset shadow
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x8C000000), Color(0x14000000)),
                    ),
                    CellShape,
                ),
        )

        if (obstacle != CellObstacle.NONE) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(1.dp)
                    .graphicsLayer {
                        scaleX = clearScale
                        scaleY = clearScale
                        alpha = clearAlpha
                    },
            ) {
                ObstacleTile(obstacle = obstacle, isHighlightClear = isHighlightClear)
            }
        }

        if (cell.color != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .padding(1.dp)
                    .graphicsLayer {
                        scaleX = clearScale
                        scaleY = clearScale
                        alpha = clearAlpha
                    },
            ) {
                GlassBlock(
                    color = cell.color,
                    isHighlightClear = isHighlightClear,
                    justPlaced = cell.justPlaced,
                )
            }
        }

        if (cell.bottle != null) {
            Box(
                Modifier
                    .matchParentSize()
                    .graphicsLayer {
                        scaleX = clearScale
                        scaleY = clearScale
                        alpha = clearAlpha
                    },
                contentAlignment = Alignment.Center,
            ) {
                GlassBottleToken(
                    color = cell.bottle,
                    iceLocked = cell.iceLocked,
                    isHighlightClear = isHighlightClear,
                )
            }
        }

        if ((ghostColor != null || ghostIsRainbowBomb) &&
            cell.color == null && cell.bottle == null &&
            obstacle == CellObstacle.NONE && ghost != null
        ) {
            Box(Modifier.matchParentSize().padding(1.dp)) {
                if (ghost.valid) {
                    if (ghostIsRainbowBomb) {
                        RainbowBombTile(isGhost = true)
                    } else {
                        GlassBlock(
                            color = ghostColor ?: ghost.piece.color,
                            isGhost = true,
                            isHighlightClear = isHighlightClear,
                        )
                    }
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .clip(ControlShape)
                            .background(Color(0x73F43F5E), ControlShape)
                            .border(2.dp, Color(0xFFFB7185), ControlShape),
                    )
                }
            }
        }
    }
}

private fun ghostColorAt(ghost: GhostPlacement?, row: Int, col: Int): GlassColor? {
    if (ghost == null) return null
    val localRow = row - ghost.row
    val localCol = col - ghost.col
    if (localRow < 0 || localCol < 0 ||
        localRow >= ghost.piece.shape.rows || localCol >= ghost.piece.shape.cols
    ) {
        return null
    }
    if (ghost.piece.shape.matrix[localRow][localCol] != 1) return null
    return ghost.piece.colorAt(localRow, localCol)
}

@Composable
private fun ComboBannerView(banner: ComboBanner, modifier: Modifier = Modifier) {
    val progress = remember(banner.id) { Animatable(0f) }
    LaunchedEffect(banner.id) {
        progress.snapTo(0f)
        progress.animateTo(1f, tween(1450, easing = androidx.compose.animation.core.LinearEasing))
    }

    val t = progress.value
    val (bannerY, bannerScale, bannerAlpha) = bannerTransform(t)

    Column(
        modifier
            .graphicsLayer {
                translationY = bannerY
                scaleX = bannerScale
                scaleY = bannerScale
                alpha = bannerAlpha
            },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = banner.title,
            style = TextStyle(
                fontFamily = DisplayFont,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color(0xFFFFE566),
                letterSpacing = (-0.025).em,
                textAlign = TextAlign.Center,
                shadow = Shadow(Color(0xFF78350F), Offset(0f, 3f), 16f),
            ),
        )
        if (banner.subtitle != null) {
            Text(
                text = banner.subtitle,
                style = TextStyle(
                    fontFamily = DisplayFont,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    letterSpacing = 0.02.em,
                    textAlign = TextAlign.Center,
                    shadow = Shadow(Color(0xE6000000), Offset(0f, 2f), 6f),
                ),
            )
        }
        Text(
            text = "+${banner.points}",
            style = TextStyle(
                fontFamily = MonoFont,
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF6EE7B7),
                textAlign = TextAlign.Center,
                shadow = Shadow(Color(0xE6000000), Offset(0f, 2f), 6f),
            ),
        )
    }
}

private fun bannerTransform(t: Float): Triple<Float, Float, Float> = when {
    t < 0.18f -> {
        val p = t / 0.18f
        Triple(18f + (-4f - 18f) * p, 0.72f + (1.08f - 0.72f) * p, p)
    }
    t < 0.30f -> {
        val p = (t - 0.18f) / 0.12f
        Triple(-4f + 4f * p, 1.08f + (1f - 1.08f) * p, 1f)
    }
    t < 0.80f -> {
        val p = (t - 0.30f) / 0.50f
        Triple(-14f * p, 1f, 1f)
    }
    else -> {
        val p = (t - 0.80f) / 0.20f
        Triple(-14f + (-14f) * p, 1f + (0.95f - 1f) * p, 1f - p)
    }
}

@Composable
private fun PieceTrayView(
    controller: GameController,
    trayHeight: Float,
    draggingUid: String?,
    onDragStart: (TrayPiece, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
) {
    val palette = LocalPalette.current
    val trayShape = PanelShape
    val maxPieceWidth = max(24f, floor((trayHeight - 16f) * 0.78f))
    val miniCellSize = max(10f, min(19f, floor(maxPieceWidth / 5.1f)))

    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Box(
            Modifier
                .padding(horizontal = 8.dp)
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .height(trayHeight.dp)
                .drawBehind {
                    drawRoundRect(
                        color = palette.trayLip,
                        topLeft = Offset(0f, 5.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(Radii.panel.toPx()),
                    )
                }
                .clip(trayShape)
                .background(
                    Brush.verticalGradient(listOf(palette.trayTop, palette.trayBottom)),
                    trayShape,
                )
                .border(2.dp, palette.trayBorder, trayShape)
                .padding(8.dp),
        ) {
            // Top dock specular accent line
            Box(
                Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 1.dp)
                    .width(260.dp)
                    .height(2.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Color(0xFFFDE68A), Color.Transparent),
                        ),
                        RoundedCornerShape(50),
                    ),
            )

            Row(
                Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                for (piece in controller.tray) {
                    TrayPieceSlot(
                        piece = piece,
                        isSelected = controller.selectedUid == piece.uid,
                        isDragging = draggingUid == piece.uid,
                        isPlaceable = controller.isPlaceable(piece),
                        miniCellSize = miniCellSize.toInt(),
                        onDragStart = onDragStart,
                        onDragMove = onDragMove,
                        onDragEnd = onDragEnd,
                        onTap = { controller.selectPiece(piece) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RowScope.TrayPieceSlot(
    piece: TrayPiece,
    isSelected: Boolean,
    isDragging: Boolean,
    isPlaceable: Boolean,
    miniCellSize: Int,
    onDragStart: (TrayPiece, Offset) -> Unit,
    onDragMove: (Offset) -> Unit,
    onDragEnd: () -> Unit,
    onTap: () -> Unit,
) {
    val palette = LocalPalette.current
    val material = GLASS_MATERIALS.getValue(piece.color)
    val isUsed = piece.used
    val rows = piece.shape.rows
    val cols = piece.shape.cols

    val cellPx = when {
        piece.isRainbowBomb -> min(34, miniCellSize + 14)
        max(rows, cols) >= 5 -> max(9, miniCellSize - 2)
        max(rows, cols) <= 2 -> miniCellSize + 4
        else -> miniCellSize
    }

    var coordinates by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val slotShape = ControlShape

    Box(
        Modifier
            .weight(1f)
            .fillMaxHeight()
            .onGloballyPositioned { coordinates = it }
            .pointerInput(piece.uid, isUsed) {
                if (isUsed) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    val startRoot = coordinates?.localToWindow(down.position) ?: down.position
                    onDragStart(piece, startRoot)
                    var moved = false
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) break
                        if (change.positionChanged()) {
                            moved = true
                            val root = coordinates?.localToWindow(change.position) ?: change.position
                            onDragMove(root)
                            change.consume()
                        }
                    }
                    if (moved) onDragEnd() else onTap()
                }
            }
            .graphicsLayer {
                if (isDragging) {
                    scaleX = 0.95f
                    scaleY = 0.95f
                    alpha = 0.35f
                } else if (isSelected) {
                    translationY = -2f
                    scaleX = 1.03f
                    scaleY = 1.03f
                } else if (isUsed) {
                    alpha = 0.45f
                } else if (!isPlaceable) {
                    alpha = 0.45f
                }
            }
            .drawBehind {
                if (isSelected) {
                    drawRoundRect(
                        color = Color(0xFFF59E0B).copy(alpha = 0.35f),
                        topLeft = Offset(0f, 6.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(Radii.control.toPx()),
                    )
                }
            }
            .clip(slotShape)
            .background(
                when {
                    isUsed -> Brush.verticalGradient(listOf(palette.traySlot, palette.traySlot))
                    piece.isRainbowBomb -> Brush.radialGradient(
                        listOf(Color(0x57FBBF24), palette.traySlot),
                    )
                    isSelected -> Brush.radialGradient(listOf(material.glow, palette.traySlot))
                    else -> Brush.radialGradient(listOf(Color(0x14FFFFFF), palette.traySlot))
                },
                slotShape,
            )
            .border(
                2.dp,
                when {
                    isSelected -> Color(0xFFFDE047)
                    piece.isRainbowBomb && !isUsed -> Color(0xFFFBBF24)
                    isDragging -> material.topBevel
                    else -> palette.traySlotBorder
                },
                slotShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (!isUsed && piece.isRainbowBomb) {
            Box(
                Modifier
                    .align(Alignment.TopStart)
                    .padding(4.dp)
                    .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "WILD",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        letterSpacing = 0.04.em,
                    ),
                )
            }
        }

        if (!isUsed && isSelected) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                    .padding(horizontal = 4.dp, vertical = 1.dp),
            ) {
                Text(
                    text = "READY",
                    style = TextStyle(
                        fontFamily = DisplayFont,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Black,
                        color = Color(0xFF0F172A),
                        letterSpacing = 0.04.em,
                    ),
                )
            }
        }

        if (!isUsed && !isPlaceable) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .size(16.dp)
                    .background(Color(0xFFE11D48), RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                IconGlyph(icon = Icons.Lock, tint = Color.White, iconSize = 10.dp)
            }
        }

        if (isUsed) {
            Box(
                Modifier
                    .size(28.dp)
                    .background(Color(0x26C0F0C0), RoundedCornerShape(50))
                    .border(1.dp, Color(0x59A7F3D0), RoundedCornerShape(50)),
                contentAlignment = Alignment.Center,
            ) {
                IconGlyph(icon = Icons.Check, tint = Color(0xFF34D399), iconSize = 14.dp)
            }
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (r in 0 until rows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        for (c in 0 until cols) {
                            Box(Modifier.size(cellPx.dp)) {
                                if (piece.shape.matrix[r][c] == 1) {
                                    if (piece.isRainbowBomb) {
                                        RainbowBombTile()
                                    } else {
                                        GlassBlock(color = piece.colorAt(r, c))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun computeGhost(
    controller: GameController,
    drag: DragState?,
    boardSize: Float,
    cellSize: Float,
): GhostPlacement? {
    if (drag == null || !drag.hasMoved) return null
    val target = gridTarget(controller, drag, boardSize) ?: return null
    val valid = canPlacePiece(controller.grid, drag.piece.shape, target.first, target.second)
    return GhostPlacement(drag.piece, target.first, target.second, valid)
}

private fun gridTarget(
    controller: GameController,
    drag: DragState,
    boardSize: Float,
): Pair<Int, Int>? {
    val bounds = controller.boardBounds
    if (bounds.width <= 0f) return null

    val pad = max(6f, floor(bounds.width * 0.022f + 0.5f))
    val step = (bounds.width - pad * 2f) / GRID_SIZE
    if (step <= 0f) return null

    val liftY = step * 1.65f
    val visualCenterX = drag.pointerX
    val visualCenterY = drag.pointerY - liftY

    val pieceRows = drag.piece.shape.rows
    val pieceCols = drag.piece.shape.cols

    val topLeftX = visualCenterX - pieceCols * step / 2f
    val topLeftY = visualCenterY - pieceRows * step / 2f

    val col = floor((topLeftX - (bounds.left + pad)) / step + 0.5f).toInt()
    val row = floor((topLeftY - (bounds.top + pad)) / step + 0.5f).toInt()

    if (row < -1 || col < -1 || row + pieceRows > GRID_SIZE + 1 ||
        col + pieceCols > GRID_SIZE + 1
    ) {
        return null
    }

    val clampedRow = max(0, min(GRID_SIZE - pieceRows, row))
    val clampedCol = max(0, min(GRID_SIZE - pieceCols, col))

    if (visualCenterX < bounds.left - step * 0.6f ||
        visualCenterX > bounds.right + step * 0.6f ||
        visualCenterY < bounds.top - step * 0.6f ||
        visualCenterY > bounds.bottom + step * 0.6f
    ) {
        return null
    }

    return clampedRow to clampedCol
}

@Composable
fun TopHud(
    score: Int,
    bestScore: Int,
    mode: GameMode,
    level: Int,
    bottlesCollectedInLevel: Int,
    bottleGoal: Int,
    levelBottleColors: List<GlassColor>,
    timeLeft: Double,
    feverTimeLeft: Double,
    feverCharge: Int,
    movesLeft: Int,
    vaultRemainingTargets: Int,
    vaultTotalTargets: Int,
    alchemyQuotas: List<com.glassblast.app.model.AlchemyQuota>,
    streak: Int,
    hammerCount: Int,
    hammerCharge: Int,
    hammerMode: Boolean,
    theme: ThemeMode,
    soundEnabled: Boolean,
    onToggleHammer: () -> Unit,
    onToggleTheme: () -> Unit,
    onToggleSound: () -> Unit,
    onPause: () -> Unit,
) {
    val palette = LocalPalette.current
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val isFever = mode == GameMode.BLITZ && feverTimeLeft > 0
    val isLowTime = mode == GameMode.BLITZ && timeLeft <= 10

    val modeBadgeColor = when (mode) {
        GameMode.QUEST -> Color(0xFFFBBF24)
        GameMode.BLITZ -> Color(0xFF22D3EE)
        GameMode.ALCHEMY -> Color(0xFFF472B6)
        GameMode.VAULT -> Color(0xFF34D399)
        GameMode.CLASSIC -> Color(0xFF60A5FA)
    }

    Row(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .weight(1f)
                .drawBehind {
                    drawRoundRect(
                        color = palette.plaqueLip,
                        topLeft = Offset(0f, 4.dp.toPx()),
                        size = Size(size.width, size.height),
                        cornerRadius = CornerRadius(Radii.panel.toPx()),
                    )
                }
                .clip(PanelShape)
                .background(
                    Brush.verticalGradient(listOf(palette.plaqueTop, palette.plaqueBottom)),
                    PanelShape,
                )
                .border(
                    2.dp,
                    if (isFever) Color(0xFFFDE047) else palette.plaqueBorder,
                    PanelShape,
                )
                .padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // Score and mode crest
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (screenWidth >= 380) {
                        Box(
                            Modifier
                                .size(36.dp)
                                .background(Color(0x73202F4B), ControlShape)
                                .border(2.dp, modeBadgeColor, ControlShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            IconGlyph(
                                icon = modeIcon(mode),
                                tint = modeBadgeColor,
                                iconSize = 16.dp,
                            )
                        }
                    }

                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = "SCORE",
                                style = TextStyle(
                                    fontFamily = SansFont,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.05.em,
                                    color = palette.plaqueSub,
                                ),
                            )
                            if (isFever) {
                                Box(
                                    Modifier
                                        .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                                        .padding(horizontal = 4.dp, vertical = 1.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        IconGlyph(
                                            icon = Icons.Zap,
                                            tint = Color(0xFF0F172A),
                                            iconSize = 9.dp,
                                            filled = true,
                                        )
                                        Text(
                                            text = "3X",
                                            style = TextStyle(
                                                fontFamily = MonoFont,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Black,
                                                color = Color(0xFF0F172A),
                                            ),
                                        )
                                    }
                                }
                            }
                        }
                        Text(
                            text = com.glassblast.app.ui.groupedOf(score),
                            style = TextStyle(
                                fontFamily = MonoFont,
                                fontSize = 19.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                letterSpacing = (-0.03).em,
                            ),
                            maxLines = 1,
                        )
                    }
                }

                // Mode-specific objective gauge
                when (mode) {
                    GameMode.QUEST -> QuestObjective(
                        level = level,
                        streak = streak,
                        bottlesCollected = bottlesCollectedInLevel,
                        bottleGoal = bottleGoal,
                        levelBottleColors = levelBottleColors,
                        showTokens = screenWidth >= 430,
                    )

                    GameMode.BLITZ -> BlitzObjective(
                        timeLeft = timeLeft,
                        feverTimeLeft = feverTimeLeft,
                        feverCharge = feverCharge,
                    )

                    GameMode.ALCHEMY -> AlchemyObjective(
                        level = level,
                        movesLeft = movesLeft,
                        quotas = alchemyQuotas,
                    )

                    GameMode.VAULT -> VaultObjective(
                        level = level,
                        movesLeft = movesLeft,
                        remaining = vaultRemainingTargets,
                        total = vaultTotalTargets,
                    )

                    GameMode.CLASSIC -> ClassicObjective(streak = streak)
                }

                // Best score
                Column(horizontalAlignment = Alignment.End) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        IconGlyph(
                            icon = Icons.Crown,
                            tint = Color(0xFFFCD34D),
                            iconSize = 12.dp,
                            filled = true,
                            fillTint = Color(0xFFFBBF24),
                        )
                        Text(
                            text = "BEST",
                            style = TextStyle(
                                fontFamily = SansFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.05.em,
                                color = palette.plaqueSub,
                            ),
                        )
                    }
                    Text(
                        text = com.glassblast.app.ui.groupedOf(bestScore),
                        style = TextStyle(
                            fontFamily = MonoFont,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFFFDE68A),
                        ),
                        maxLines = 1,
                    )
                }
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (mode == GameMode.QUEST || mode == GameMode.VAULT || mode == GameMode.CLASSIC) {
                GameIconButton(
                    label = if (hammerCount > 0) {
                        if (hammerMode) {
                            "Cancel Prism Hammer"
                        } else {
                            "Use Prism Hammer ($hammerCount ready)"
                        }
                    } else {
                        "Prism Hammer charging ($hammerCharge/3 clears)"
                    },
                    variant = if (hammerMode) {
                        GameButtonVariant.PRIMARY
                    } else if (hammerCount > 0) {
                        GameButtonVariant.SECONDARY
                    } else {
                        GameButtonVariant.NEUTRAL
                    },
                    compact = true,
                    onClick = onToggleHammer,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        IconGlyph(
                            icon = Icons.Hammer,
                            tint = if (hammerMode) Color(0xFF1E1403) else Color.White,
                            iconSize = 16.dp,
                        )
                        Box(
                            Modifier
                                .align(Alignment.BottomEnd)
                                .offset(x = 4.dp, y = 4.dp)
                                .background(Color(0xFF0F172A), RoundedCornerShape(4.dp))
                                .border(1.dp, Color(0x99FBBF24), RoundedCornerShape(4.dp))
                                .padding(horizontal = 3.dp),
                        ) {
                            Text(
                                text = if (hammerCount > 0) hammerCount.toString() else "$hammerCharge/3",
                                style = TextStyle(
                                    fontFamily = MonoFont,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Black,
                                    color = Color(0xFFFCD34D),
                                ),
                            )
                        }
                    }
                }
            }

            GameIconButton(
                label = if (theme == ThemeMode.DARK) "Switch to light theme" else "Switch to dark theme",
                variant = GameButtonVariant.NEUTRAL,
                compact = true,
                onClick = onToggleTheme,
            ) {
                IconGlyph(
                    icon = if (theme == ThemeMode.DARK) Icons.Sun else Icons.Moon,
                    tint = if (theme == ThemeMode.DARK) Color(0xFFFCD34D) else Color(0xFFBAE6FD),
                    iconSize = 16.dp,
                )
            }
            GameIconButton(
                label = if (soundEnabled) "Mute sound" else "Enable sound",
                variant = GameButtonVariant.NEUTRAL,
                compact = true,
                onClick = onToggleSound,
            ) {
                IconGlyph(
                    icon = if (soundEnabled) Icons.Volume2 else Icons.VolumeX,
                    tint = if (soundEnabled) Color(0xFF6EE7B7) else Color(0xFFFDA4AF),
                    iconSize = 16.dp,
                )
            }
            GameIconButton(
                label = "Pause game",
                variant = GameButtonVariant.SECONDARY,
                compact = true,
                onClick = onPause,
            ) {
                IconGlyph(
                    icon = Icons.Pause,
                    tint = Color.White,
                    iconSize = 16.dp,
                    filled = true,
                )
            }
        }
    }
}

@Composable
private fun QuestObjective(
    level: Int,
    streak: Int,
    bottlesCollected: Int,
    bottleGoal: Int,
    levelBottleColors: List<GlassColor>,
    showTokens: Boolean,
) {
    val palette = LocalPalette.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = "Lv $level",
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.05.em,
                    color = palette.plaqueSub,
                ),
            )
            if (streak >= 2) {
                Box(
                    Modifier
                        .background(Color(0xFFFBBF24), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 1.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconGlyph(
                            icon = Icons.Flame,
                            tint = Color(0xFF0F172A),
                            iconSize = 9.dp,
                            filled = true,
                        )
                        Text(
                            text = "x$streak",
                            style = TextStyle(
                                fontFamily = MonoFont,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A),
                            ),
                        )
                    }
                }
            }
        }

        if (!showTokens) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 2.dp),
            ) {
                Box(Modifier.size(16.dp)) {
                    GlassBottleToken(
                        color = levelBottleColors.firstOrNull() ?: GlassColor.TURQUOISE,
                        compact = true,
                    )
                }
                Text(
                    text = "$bottlesCollected/$bottleGoal",
                    style = TextStyle(
                        fontFamily = MonoFont,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                    ),
                )
            }
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(top = 4.dp),
            ) {
                for (index in 0 until bottleGoal) {
                    val collected = index < bottlesCollected
                    val color = levelBottleColors.getOrNull(index) ?: GlassColor.TURQUOISE
                    Box(
                        Modifier
                            .size(18.dp)
                            .graphicsLayer {
                                if (collected) {
                                    scaleX = 1.1f
                                    scaleY = 1.1f
                                    alpha = 1f
                                } else {
                                    alpha = 0.4f
                                }
                            },
                    ) {
                        GlassBottleToken(color = color, compact = true)
                    }
                }
            }
        }
    }
}

@Composable
private fun BlitzObjective(
    timeLeft: Double,
    feverTimeLeft: Double,
    feverCharge: Int,
) {
    val isLowTime = timeLeft <= 10
    val isFever = feverTimeLeft > 0

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            IconGlyph(
                icon = Icons.Clock,
                tint = if (isLowTime) Color(0xFFFDA4AF) else Color(0xFF67E8F9),
                iconSize = 12.dp,
            )
            Text(
                text = formatSeconds(timeLeft),
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isLowTime) Color(0xFFFDA4AF) else Color(0xFFA5F3FC),
                ),
            )
        }

        Box(
            Modifier
                .padding(top = 4.dp)
                .width(56.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xB30F172A), RoundedCornerShape(50)),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(
                        if (feverTimeLeft > 0) {
                            1f
                        } else {
                            (feverCharge / 4f).coerceIn(0f, 1f)
                        },
                    )
                    .background(Color(0xFFFDE047), RoundedCornerShape(50)),
            )
        }

        Box(
            Modifier
                .padding(top = 4.dp)
                .width(80.dp)
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xB30F172A), RoundedCornerShape(50)),
        ) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth((timeLeft / 60.0).coerceIn(0.0, 1.0).toFloat())
                    .background(
                        if (isLowTime) {
                            Color(0xFFFB7185)
                        } else if (isFever) {
                            Color(0xFFFDE047)
                        } else {
                            Color(0xFF22D3EE)
                        },
                        RoundedCornerShape(50),
                    ),
            )
        }
    }
}

@Composable
private fun AlchemyObjective(
    level: Int,
    movesLeft: Int,
    quotas: List<com.glassblast.app.model.AlchemyQuota>,
) {
    val palette = LocalPalette.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Stg $level",
                style = TextStyle(
                    fontFamily = SansFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = 0.04.em,
                    color = palette.plaqueSub,
                ),
            )
            Text(
                text = "·",
                style = TextStyle(color = Color(0xFFCBD5E1), fontSize = 10.sp),
            )
            Text(
                text = "$movesLeft mv",
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (movesLeft <= 4) Color(0xFFFDA4AF) else Color(0xFF6EE7B7),
                ),
            )
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(top = 4.dp),
        ) {
            for (quota in quotas) {
                val done = quota.cleared >= quota.target
                val material = GLASS_MATERIALS.getValue(quota.color)
                Row(
                    Modifier
                        .background(Color(0x8C0F172A), RoundedCornerShape(6.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Box(
                        Modifier
                            .size(10.dp)
                            .background(
                                Brush.linearGradient(
                                    listOf(
                                        material.coreTop,
                                        material.coreMid,
                                        material.coreBottom,
                                    ),
                                ),
                                RoundedCornerShape(3.dp),
                            )
                            .border(1.dp, Color(0x99FFFFFF), RoundedCornerShape(3.dp)),
                    )
                    if (done) {
                        IconGlyph(icon = Icons.Check, tint = Color(0xFF34D399), iconSize = 10.dp)
                    } else {
                        Text(
                            text = "${quota.cleared}/${quota.target}",
                            style = TextStyle(
                                fontFamily = MonoFont,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VaultObjective(level: Int, movesLeft: Int, remaining: Int, total: Int) {
    val palette = LocalPalette.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "Vault $level",
            style = TextStyle(
                fontFamily = SansFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.05.em,
                color = palette.plaqueSub,
            ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            Text(
                text = "$movesLeft mv",
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (movesLeft <= 4) Color(0xFFFDA4AF) else Color(0xFF6EE7B7),
                ),
            )
            Text(
                text = "·",
                style = TextStyle(color = Color(0xFF94A3B8), fontSize = 12.sp),
            )
            Text(
                text = "${total - remaining}/$total",
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFDE68A),
                ),
            )
        }
    }
}

@Composable
private fun ClassicObjective(streak: Int) {
    val palette = LocalPalette.current

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "STREAK",
            style = TextStyle(
                fontFamily = SansFont,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.05.em,
                color = palette.plaqueSub,
            ),
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(top = 2.dp),
        ) {
            IconGlyph(
                icon = Icons.Flame,
                tint = if (streak >= 2) Color(0xFFFBBF24) else Color(0xFF94A3B8),
                iconSize = 16.dp,
                filled = streak >= 2,
            )
            Text(
                text = "x${max(1, streak)}",
                style = TextStyle(
                    fontFamily = MonoFont,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                ),
            )
        }
    }
}

private fun formatSeconds(value: Double): String {
    val rounded = floor(value * 10.0 + 0.5) / 10.0
    return String.format(java.util.Locale.US, "%.1fs", rounded)
}
