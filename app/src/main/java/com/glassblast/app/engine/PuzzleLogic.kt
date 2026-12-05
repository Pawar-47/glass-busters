package com.glassblast.app.engine

import com.glassblast.app.model.AlchemyQuota
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.GLASS_COLORS
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GlassColor
import com.glassblast.app.model.GridCell
import com.glassblast.app.model.PieceShape
import com.glassblast.app.model.TrayPiece
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

const val GRID_SIZE = 8

val PIECE_SHAPES: List<PieceShape> = listOf(
    PieceShape("dot-1", "1x1 Shard", listOf(listOf(1))),
    PieceShape("bar-2h", "2x1 Bar", listOf(listOf(1, 1))),
    PieceShape("bar-2v", "1x2 Bar", listOf(listOf(1), listOf(1))),
    PieceShape("bar-3h", "3x1 Bar", listOf(listOf(1, 1, 1))),
    PieceShape("bar-3v", "1x3 Bar", listOf(listOf(1), listOf(1), listOf(1))),
    PieceShape("bar-4h", "4x1 Beam", listOf(listOf(1, 1, 1, 1))),
    PieceShape("bar-4v", "1x4 Beam", listOf(listOf(1), listOf(1), listOf(1), listOf(1))),
    PieceShape("bar-5h", "5x1 Prism", listOf(listOf(1, 1, 1, 1, 1))),
    PieceShape("bar-5v", "1x5 Prism", listOf(listOf(1), listOf(1), listOf(1), listOf(1), listOf(1))),
    PieceShape("sq-2", "2x2 Cube", listOf(listOf(1, 1), listOf(1, 1))),
    PieceShape("sq-3", "3x3 Block", listOf(listOf(1, 1, 1), listOf(1, 1, 1), listOf(1, 1, 1))),
    PieceShape("corner-2a", "Mini L", listOf(listOf(1, 0), listOf(1, 1))),
    PieceShape("corner-2b", "Mini J", listOf(listOf(0, 1), listOf(1, 1))),
    PieceShape("corner-2c", "Mini Corner", listOf(listOf(1, 1), listOf(1, 0))),
    PieceShape("L-3a", "L-Prism", listOf(listOf(1, 0), listOf(1, 0), listOf(1, 1))),
    PieceShape("L-3b", "J-Prism", listOf(listOf(0, 1), listOf(0, 1), listOf(1, 1))),
    PieceShape("T-3", "T-Crown", listOf(listOf(1, 1, 1), listOf(0, 1, 0))),
    PieceShape("Z-3", "Z-Zig", listOf(listOf(1, 1, 0), listOf(0, 1, 1))),
    PieceShape("big-L", "Grand Corner", listOf(listOf(1, 0, 0), listOf(1, 0, 0), listOf(1, 1, 1))),
)

private var uidCounter = 1

private fun nextUid(): String {
    val suffix = (0 until 4)
        .map { (('0'..'9') + ('a'..'z')).random() }
        .joinToString("")
    return "piece-${uidCounter++}-$suffix"
}

data class ClearedCell(
    val row: Int,
    val col: Int,
    val color: GlassColor,
    val wasBottle: Boolean,
)

fun createEmptyGrid(): List<List<GridCell>> = List(GRID_SIZE) {
    List(GRID_SIZE) { GridCell() }
}

fun cloneGrid(grid: List<List<GridCell>>): List<List<GridCell>> =
    grid.map { row -> row.toList() }

fun countPieceCells(shape: PieceShape): Int = shape.cellCount()

fun isCellBlockedForPlacement(cell: GridCell): Boolean = cell.isBlockedForPlacement

fun isCellFilledForLine(cell: GridCell): Boolean = cell.isFilledForLine

fun canPlacePiece(
    grid: List<List<GridCell>>,
    shape: PieceShape,
    startRow: Int,
    startCol: Int,
): Boolean {
    val rows = shape.matrix.size
    val cols = shape.matrix[0].size

    if (startRow < 0 || startCol < 0 || startRow + rows > GRID_SIZE || startCol + cols > GRID_SIZE) {
        return false
    }

    for (r in 0 until rows) {
        for (c in 0 until cols) {
            if (shape.matrix[r][c] == 1) {
                if (isCellBlockedForPlacement(grid[startRow + r][startCol + c])) {
                    return false
                }
            }
        }
    }
    return true
}

fun canPieceFitAnywhere(grid: List<List<GridCell>>, shape: PieceShape): Boolean {
    val rows = shape.matrix.size
    val cols = shape.matrix[0].size
    for (r in 0..(GRID_SIZE - rows)) {
        for (c in 0..(GRID_SIZE - cols)) {
            if (canPlacePiece(grid, shape, r, c)) return true
        }
    }
    return false
}

fun hasAnyValidMove(grid: List<List<GridCell>>, tray: List<TrayPiece>): Boolean =
    tray.any { piece -> !piece.used && canPieceFitAnywhere(grid, piece.shape) }

private fun randomColor(palette: List<GlassColor> = GLASS_COLORS): GlassColor =
    palette[Random.nextInt(palette.size)]

private fun isOccupied(grid: List<List<GridCell>>, r: Int, c: Int): Boolean {
    if (r < 0 || r >= GRID_SIZE || c < 0 || c >= GRID_SIZE) return false
    return grid[r][c].color != null
}

fun generateTrayPieces(
    grid: List<List<GridCell>>,
    mode: GameMode = GameMode.QUEST,
    activePalette: List<GlassColor> = GLASS_COLORS,
): List<TrayPiece> {
    if (mode == GameMode.ALCHEMY) {
        return generateAlchemyTray(grid, activePalette)
    }

    val pieces = mutableListOf<TrayPiece>()
    val smallShapes = PIECE_SHAPES.filter { it.cellCount() <= 3 }

    // In Time Blitz & Vault Breaker, bias slightly toward crisp 1-4 cell shapes for snappy flow
    val basePool =
        if (mode == GameMode.BLITZ || mode == GameMode.VAULT) {
            PIECE_SHAPES.filter {
                it.id != "sq-3" && it.id != "big-L" && it.id != "bar-5h" && it.id != "bar-5v"
            }
        } else {
            PIECE_SHAPES.filter { it.id != "sq-3" && it.id != "big-L" }
        }

    for (i in 0 until 3) {
        val pool =
            if (mode == GameMode.QUEST || mode == GameMode.CLASSIC) {
                if (Random.nextDouble() < 0.88) basePool else PIECE_SHAPES
            } else {
                basePool
            }
        val shape = pool[Random.nextInt(pool.size)]
        pieces.add(
            TrayPiece(
                uid = nextUid(),
                shape = shape,
                color = randomColor(activePalette),
            ),
        )
    }

    // Fairness guarantee: ensure at least one piece fits if any small shape fits
    if (!hasAnyValidMove(grid, pieces)) {
        val fittingSmall = smallShapes.filter { canPieceFitAnywhere(grid, it) }
        if (fittingSmall.isNotEmpty()) {
            val picked = fittingSmall[Random.nextInt(fittingSmall.size)]
            pieces[0] = TrayPiece(
                uid = nextUid(),
                shape = picked,
                color = randomColor(activePalette),
            )
        }
    }

    return pieces
}

/* ============================================================================
   COLOR ALCHEMY ENGINE (Cluster Match-4+ & Prismatic Catalyst)
   ============================================================================ */

private val ALCHEMY_SHAPES: List<PieceShape> = PIECE_SHAPES.filter {
    it.cellCount() <= 4 && it.id != "bar-4h" && it.id != "bar-4v"
}

fun generateAlchemyTray(
    grid: List<List<GridCell>>,
    palette: List<GlassColor>,
): List<TrayPiece> {
    val pieces = mutableListOf<TrayPiece>()
    for (i in 0 until 3) {
        val shape = ALCHEMY_SHAPES[Random.nextInt(ALCHEMY_SHAPES.size)]
        val primary = randomColor(palette)
        val secondary = randomColor(palette)
        val multiColor = shape.cellCount() >= 2 && Random.nextDouble() < 0.55

        val cellColors = shape.matrix.mapIndexed { r, row ->
            row.mapIndexed { c, value ->
                when {
                    value != 1 -> null
                    !multiColor -> primary
                    (r + c) % 2 == 0 -> primary
                    else -> secondary
                }
            }
        }

        pieces.add(
            TrayPiece(
                uid = nextUid(),
                shape = shape,
                color = primary,
                cellColors = cellColors,
            ),
        )
    }

    if (!hasAnyValidMove(grid, pieces)) {
        val dot = PIECE_SHAPES[0]
        if (canPieceFitAnywhere(grid, dot)) {
            val color = randomColor(palette)
            pieces[0] = TrayPiece(
                uid = nextUid(),
                shape = dot,
                color = color,
                cellColors = listOf(listOf(color)),
            )
        }
    }

    return pieces
}

data class AlchemySetup(
    val grid: List<List<GridCell>>,
    val quotas: List<AlchemyQuota>,
    val activePalette: List<GlassColor>,
    val movesLimit: Int,
)

fun createAlchemyStage(stage: Int): AlchemySetup {
    val grid = createEmptyGrid().toMutableList()
    val paletteCount = min(3 + (stage - 1) / 2, 5)
    // Rotate palette deterministically per stage
    val offset = stage % GLASS_COLORS.size
    val rotated = GLASS_COLORS.drop(offset) + GLASS_COLORS.take(offset)
    val activePalette = rotated.take(paletteCount)

    // Target quotas: 3 main colors from activePalette
    val targetPerColor = min(8 + (stage - 1) * 2, 16)
    val quotas = activePalette.take(3).map { color ->
        AlchemyQuota(color = color, target = targetPerColor, cleared = 0)
    }

    // Seed 10-16 scattered starter crystals without pre-forming clusters of 4
    val starterCount = min(10 + stage, 16)
    var placed = 0
    var tries = 0
    while (placed < starterCount && tries < 120) {
        tries++
        val r = 1 + Random.nextInt(GRID_SIZE - 2)
        val c = 1 + Random.nextInt(GRID_SIZE - 2)
        if (grid[r][c].color != null) continue
        val candidate = randomColor(activePalette)
        // Avoid creating 3+ adjacent same color at start
        var sameNeighbors = 0
        for (dir in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
            val nr = r + dir.first
            val nc = c + dir.second
            if (nr in 0 until GRID_SIZE && nc in 0 until GRID_SIZE) {
                if (grid[nr][nc].color == candidate) sameNeighbors++
            }
        }
        if (sameNeighbors <= 1) {
            grid[r][c] = grid[r][c].copy(color = candidate)
            placed++
        }
    }

    val movesLimit = max(18, 24 - (stage - 1) / 2)
    return AlchemySetup(
        grid = grid.map { it.toList() },
        quotas = quotas,
        activePalette = activePalette,
        movesLimit = movesLimit,
    )
}

private fun findColorCluster(
    grid: List<List<GridCell>>,
    startR: Int,
    startC: Int,
    targetColor: GlassColor,
): List<Pair<Int, Int>> {
    val visited = mutableSetOf<String>()
    val queue = ArrayDeque<Pair<Int, Int>>()
    queue.add(startR to startC)
    val cluster = mutableListOf<Pair<Int, Int>>()
    visited.add("$startR-$startC")

    while (queue.isNotEmpty()) {
        val (r, c) = queue.removeFirst()
        cluster.add(r to c)

        for (dir in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
            val nr = r + dir.first
            val nc = c + dir.second
            val key = "$nr-$nc"
            if (
                nr in 0 until GRID_SIZE &&
                nc in 0 until GRID_SIZE &&
                key !in visited &&
                grid[nr][nc].color == targetColor
            ) {
                visited.add(key)
                queue.add(nr to nc)
            }
        }
    }
    return cluster
}

fun previewAlchemyMatches(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
): Set<String> {
    val virtual = cloneGrid(grid).toMutableList()
    val placedCoords = mutableListOf<Triple<Int, Int, GlassColor>>()

    for (r in piece.shape.matrix.indices) {
        for (c in piece.shape.matrix[0].indices) {
            if (piece.shape.matrix[r][c] == 1) {
                val color = piece.colorAt(r, c)
                val vr = startRow + r
                val vc = startCol + c
                virtual[vr] = virtual[vr].toMutableList().also {
                    it[vc] = it[vc].copy(color = color)
                }
                placedCoords.add(Triple(vr, vc, color))
            }
        }
    }

    val highlighted = mutableSetOf<String>()
    for ((r, c, color) in placedCoords) {
        if ("$r-$c" in highlighted) continue
        val cluster = findColorCluster(virtual, r, c, color)
        if (cluster.size >= 4) {
            cluster.forEach { (cr, cc) -> highlighted.add("$cr-$cc") }
        }
    }
    return highlighted
}

data class AlchemyOutcome(
    val nextGrid: List<List<GridCell>>,
    val clearedCells: List<ClearedCell>,
    val nextQuotas: List<AlchemyQuota>,
    val clusterCount: Int,
    val maxClusterSize: Int,
    val triggeredNova: Boolean,
    val pointsEarned: Int,
)

fun applyAlchemyPlacement(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
    quotas: List<AlchemyQuota>,
    nextStreak: Int,
): AlchemyOutcome {
    val nextGrid = cloneGrid(grid).map { row ->
        row.map { cell -> cell.copy(justPlaced = false, clearing = false) }
    }.toMutableList()

    val placedCoords = mutableListOf<Triple<Int, Int, GlassColor>>()
    for (r in piece.shape.matrix.indices) {
        for (c in piece.shape.matrix[0].indices) {
            if (piece.shape.matrix[r][c] == 1) {
                val cellColor = piece.colorAt(r, c)
                val tr = startRow + r
                val tc = startCol + c
                nextGrid[tr] = nextGrid[tr].toMutableList().also {
                    it[tc] = it[tc].copy(color = cellColor, justPlaced = true)
                }
                placedCoords.add(Triple(tr, tc, cellColor))
            }
        }
    }

    val toClear = linkedMapOf<String, ClearedCell>()
    var clusterCount = 0
    var maxClusterSize = 0
    var triggeredNova = false

    for ((r, c, color) in placedCoords) {
        if ("$r-$c" in toClear) continue
        val cluster = findColorCluster(nextGrid, r, c, color)
        if (cluster.size >= 4) {
            clusterCount++
            maxClusterSize = max(maxClusterSize, cluster.size)
            cluster.forEach { (cr, cc) ->
                toClear["$cr-$cc"] = ClearedCell(cr, cc, color, false)
            }

            // Cluster of 6+ triggers a 3x3 Prismatic Nova around the placed anchor!
            if (cluster.size >= 6) {
                triggeredNova = true
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = r + dr
                        val nc = c + dc
                        if (nr in 0 until GRID_SIZE && nc in 0 until GRID_SIZE) {
                            val adjColor = nextGrid[nr][nc].color
                            if (adjColor != null) {
                                toClear["$nr-$nc"] = ClearedCell(nr, nc, adjColor, false)
                            }
                        }
                    }
                }
            }
        }
    }

    val nextQuotas = quotas.map { it.copy() }
    val clearedCells = mutableListOf<ClearedCell>()

    for (item in toClear.values) {
        clearedCells.add(item.copy(wasBottle = triggeredNova))
        nextGrid[item.row] = nextGrid[item.row].toMutableList().also {
            it[item.col] = it[item.col].copy(
                color = null,
                justPlaced = false,
            )
        }

        val quotaIndex = nextQuotas.indexOfFirst { it.color == item.color }
        if (quotaIndex >= 0) {
            val quota = nextQuotas[quotaIndex]
            nextQuotas[quotaIndex] = quota.copy(cleared = min(quota.target, quota.cleared + 1))
        }
    }

    val placementPoints = placedCoords.size * 10
    val clusterPoints =
        if (clearedCells.isNotEmpty()) {
            clearedCells.size * 45 * max(1, clusterCount) * max(1, nextStreak) +
                (if (triggeredNova) 250 else 0)
        } else {
            0
        }

    return AlchemyOutcome(
        nextGrid = nextGrid.map { it.toList() },
        clearedCells = clearedCells,
        nextQuotas = nextQuotas,
        clusterCount = clusterCount,
        maxClusterSize = maxClusterSize,
        triggeredNova = triggeredNova,
        pointsEarned = placementPoints + clusterPoints,
    )
}

/* ============================================================================
   LEVEL & BOARD SETUPS FOR QUEST, BLITZ, VAULT, CLASSIC
   ============================================================================ */

data class ModeBoardSetup(
    val grid: List<List<GridCell>>,
    val bottleGoal: Int,
    val sealsTotal: Int,
    val movesLimit: Int,
    val quotas: List<AlchemyQuota>,
    val activePalette: List<GlassColor>,
)

private data class VaultTemplate(
    val pillars: List<Pair<Int, Int>>,
    val seals: List<Pair<Int, Int>>,
    val bottles: List<Pair<Int, Int>>,
    val moves: Int,
)

private val VAULT_TEMPLATES: List<VaultTemplate> = listOf(
    VaultTemplate(
        pillars = listOf(0 to 0, 0 to 7, 7 to 0, 7 to 7),
        seals = listOf(2 to 3, 2 to 4, 5 to 3, 5 to 4),
        bottles = listOf(3 to 2, 4 to 5),
        moves = 16,
    ),
    VaultTemplate(
        pillars = listOf(3 to 3, 3 to 4, 4 to 3, 4 to 4),
        seals = listOf(1 to 3, 1 to 4, 6 to 3, 6 to 4, 3 to 1, 4 to 6),
        bottles = listOf(2 to 2, 5 to 5),
        moves = 18,
    ),
    VaultTemplate(
        pillars = listOf(1 to 1, 1 to 6, 6 to 1, 6 to 6),
        seals = listOf(2 to 4, 3 to 2, 4 to 5, 5 to 3, 3 to 5, 4 to 2),
        bottles = listOf(0 to 4, 7 to 3, 3 to 3),
        moves = 18,
    ),
    VaultTemplate(
        pillars = listOf(2 to 2, 2 to 5, 5 to 2, 5 to 5, 0 to 3, 7 to 4),
        seals = listOf(1 to 3, 1 to 4, 3 to 1, 4 to 6, 6 to 3, 6 to 4, 3 to 4, 4 to 3),
        bottles = listOf(0 to 0, 7 to 7, 3 to 3),
        moves = 20,
    ),
)

fun countVaultRemainingTargets(grid: List<List<GridCell>>): Int {
    var count = 0
    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            val cell = grid[r][c]
            if (cell.bottle != null || cell.obstacle == CellObstacle.SEAL2 ||
                cell.obstacle == CellObstacle.SEAL1
            ) {
                count++
            }
        }
    }
    return count
}

fun spawnStopwatchOnGrid(grid: List<List<GridCell>>): List<List<GridCell>> {
    val next = cloneGrid(grid).toMutableList()
    val empties = mutableListOf<Pair<Int, Int>>()
    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            if (!isCellBlockedForPlacement(next[r][c])) {
                empties.add(r to c)
            }
        }
    }
    if (empties.isNotEmpty()) {
        val (r, c) = empties[Random.nextInt(empties.size)]
        next[r] = next[r].toMutableList().also {
            it[c] = it[c].copy(obstacle = CellObstacle.STOPWATCH)
        }
    }
    return next.map { it.toList() }
}

fun createBoardForMode(mode: GameMode, stage: Int): ModeBoardSetup {
    if (mode == GameMode.CLASSIC) {
        return ModeBoardSetup(
            grid = createEmptyGrid(),
            bottleGoal = 0,
            sealsTotal = 0,
            movesLimit = 0,
            quotas = emptyList(),
            activePalette = GLASS_COLORS,
        )
    }

    if (mode == GameMode.BLITZ) {
        val grid = createEmptyGrid().toMutableList()
        fun setCell(r: Int, c: Int, transform: (GridCell) -> GridCell) {
            grid[r] = grid[r].toMutableList().also { it[c] = transform(it[c]) }
        }
        // Place 2 stopwatch crystals on distinct rows/cols for instant +8s excitement
        setCell(2, 2) { it.copy(obstacle = CellObstacle.STOPWATCH) }
        setCell(5, 5) { it.copy(obstacle = CellObstacle.STOPWATCH) }
        // Sprinkle 4 decorative blocks so quick clears happen early
        setCell(2, 0) { it.copy(color = GlassColor.RUBY) }
        setCell(2, 7) { it.copy(color = GlassColor.TURQUOISE) }
        setCell(5, 1) { it.copy(color = GlassColor.GOLD) }
        setCell(5, 6) { it.copy(color = GlassColor.SAPPHIRE) }
        return ModeBoardSetup(
            grid = grid.map { it.toList() },
            bottleGoal = 0,
            sealsTotal = 0,
            movesLimit = 0,
            quotas = emptyList(),
            activePalette = GLASS_COLORS,
        )
    }

    if (mode == GameMode.ALCHEMY) {
        val setup = createAlchemyStage(stage)
        return ModeBoardSetup(
            grid = setup.grid,
            bottleGoal = 0,
            sealsTotal = 0,
            movesLimit = setup.movesLimit,
            quotas = setup.quotas,
            activePalette = setup.activePalette,
        )
    }

    if (mode == GameMode.VAULT) {
        val grid = createEmptyGrid().toMutableList()
        val template = VAULT_TEMPLATES[(stage - 1) % VAULT_TEMPLATES.size]
        fun setCell(r: Int, c: Int, transform: (GridCell) -> GridCell) {
            grid[r] = grid[r].toMutableList().also { it[c] = transform(it[c]) }
        }
        for ((r, c) in template.pillars) {
            setCell(r, c) { it.copy(obstacle = CellObstacle.PILLAR) }
        }
        for ((r, c) in template.seals) {
            setCell(r, c) { it.copy(obstacle = CellObstacle.SEAL2) }
        }
        template.bottles.forEachIndexed { idx, (r, c) ->
            setCell(r, c) {
                it.copy(bottle = GLASS_COLORS[(stage + idx) % GLASS_COLORS.size])
            }
        }
        val snapshot = grid.map { it.toList() }
        return ModeBoardSetup(
            grid = snapshot,
            bottleGoal = template.bottles.size,
            sealsTotal = countVaultRemainingTargets(snapshot),
            movesLimit = template.moves + if (stage > 4) 2 else 0,
            quotas = emptyList(),
            activePalette = GLASS_COLORS,
        )
    }

    // Bottle Quest (Main Mode)
    val grid = createEmptyGrid().toMutableList()
    val bottleGoal = min(2 + (stage - 1) / 2, 5)
    val candidates = mutableListOf<Pair<Int, Int>>()
    for (r in 1 until GRID_SIZE - 1) {
        for (c in 1 until GRID_SIZE - 1) {
            candidates.add(r to c)
        }
    }

    for (i in candidates.indices.reversed()) {
        val j = Random.nextInt(i + 1)
        val tmp = candidates[i]
        candidates[i] = candidates[j]
        candidates[j] = tmp
    }

    val chosenCols = mutableSetOf<Int>()
    val chosenRows = mutableSetOf<Int>()
    var placedBottles = 0

    for ((r, c) in candidates) {
        if (placedBottles >= bottleGoal) break
        if (placedBottles < 4 && (r in chosenRows || c in chosenCols)) continue
        val color = GLASS_COLORS[(stage + placedBottles) % GLASS_COLORS.size]
        grid[r] = grid[r].toMutableList().also { it[c] = it[c].copy(bottle = color) }
        chosenRows.add(r)
        chosenCols.add(c)
        placedBottles++
    }

    for ((r, c) in candidates) {
        if (placedBottles >= bottleGoal) break
        if (grid[r][c].bottle == null) {
            val color = GLASS_COLORS[(stage + placedBottles) % GLASS_COLORS.size]
            grid[r] = grid[r].toMutableList().also { it[c] = it[c].copy(bottle = color) }
            placedBottles++
        }
    }

    val starterBlocks = min(max(0, (stage - 1) * 2), 8)
    var added = 0
    var attempts = 0
    while (added < starterBlocks && attempts < 60) {
        attempts++
        val r = Random.nextInt(GRID_SIZE)
        val c = Random.nextInt(GRID_SIZE)
        if (!isCellBlockedForPlacement(grid[r][c])) {
            grid[r] = grid[r].toMutableList().also {
                it[c] = it[c].copy(color = randomColor())
            }
            added++
        }
    }

    return ModeBoardSetup(
        grid = grid.map { it.toList() },
        bottleGoal = bottleGoal,
        sealsTotal = 0,
        movesLimit = 0,
        quotas = emptyList(),
        activePalette = GLASS_COLORS,
    )
}

data class LinePreviewResult(
    val rowsToClear: List<Int>,
    val colsToClear: List<Int>,
    val bottlesToHarvest: List<BottleHarvest>,
)

data class BottleHarvest(val row: Int, val col: Int, val color: GlassColor)

/**
 * Predicts which rows/columns (and bottles inside them) would clear if a piece is placed at (startRow, startCol).
 */
fun previewPlacementClears(
    grid: List<List<GridCell>>,
    shape: PieceShape,
    startRow: Int,
    startCol: Int,
): LinePreviewResult {
    val virtualFilled = grid.map { row -> row.map { cell -> isCellFilledForLine(cell) } }

    for (r in shape.matrix.indices) {
        for (c in shape.matrix[0].indices) {
            if (shape.matrix[r][c] == 1) {
                virtualFilled[startRow + r][startCol + c] = true
            }
        }
    }

    val rowsToClear = mutableListOf<Int>()
    val colsToClear = mutableListOf<Int>()

    for (r in 0 until GRID_SIZE) {
        // Only clear a row if it isn't 100% pillars and every cell is filled
        if (virtualFilled[r].all { it } && grid[r].any { it.obstacle != CellObstacle.PILLAR }) {
            rowsToClear.add(r)
        }
    }

    for (c in 0 until GRID_SIZE) {
        var full = true
        var hasNonPillar = false
        for (r in 0 until GRID_SIZE) {
            if (grid[r][c].obstacle != CellObstacle.PILLAR) hasNonPillar = true
            if (!virtualFilled[r][c]) {
                full = false
                break
            }
        }
        if (full && hasNonPillar) colsToClear.add(c)
    }

    val rowSet = rowsToClear.toSet()
    val colSet = colsToClear.toSet()
    val bottlesToHarvest = mutableListOf<BottleHarvest>()

    if (rowSet.isNotEmpty() || colSet.isNotEmpty()) {
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                val bottle = grid[r][c].bottle
                if ((r in rowSet || c in colSet) && bottle != null) {
                    bottlesToHarvest.add(BottleHarvest(r, c, bottle))
                }
            }
        }
    }

    return LinePreviewResult(rowsToClear, colsToClear, bottlesToHarvest)
}

data class PlacementOutcome(
    val nextGrid: List<List<GridCell>>,
    val clearedCells: List<ClearedCell>,
    val rowsCleared: Int,
    val colsCleared: Int,
    val bottlesCollected: Int,
    val stopwatchesCollected: Int,
    val sealsBroken: Int,
    val pointsEarned: Int,
)

fun applyPiecePlacement(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
    nextStreak: Int,
    scoreMultiplier: Double = 1.0,
): PlacementOutcome {
    var nextGrid = cloneGrid(grid).map { row ->
        row.map { cell -> cell.copy(justPlaced = false, clearing = false) }
    }

    var placedCellCount = 0
    for (r in piece.shape.matrix.indices) {
        for (c in piece.shape.matrix[0].indices) {
            if (piece.shape.matrix[r][c] == 1) {
                val tr = startRow + r
                val tc = startCol + c
                nextGrid[tr] = nextGrid[tr].toMutableList().also {
                    it[tc] = it[tc].copy(color = piece.color, justPlaced = true)
                }
                placedCellCount++
            }
        }
    }

    val fullRows = mutableListOf<Int>()
    val fullCols = mutableListOf<Int>()

    for (r in 0 until GRID_SIZE) {
        if (nextGrid[r].all { isCellFilledForLine(it) } &&
            nextGrid[r].any { it.obstacle != CellObstacle.PILLAR }
        ) {
            fullRows.add(r)
        }
    }

    for (c in 0 until GRID_SIZE) {
        var allFull = true
        var hasNonPillar = false
        for (r in 0 until GRID_SIZE) {
            if (nextGrid[r][c].obstacle != CellObstacle.PILLAR) hasNonPillar = true
            if (!isCellFilledForLine(nextGrid[r][c])) {
                allFull = false
                break
            }
        }
        if (allFull && hasNonPillar) fullCols.add(c)
    }

    val rowSet = fullRows.toSet()
    val colSet = fullCols.toSet()
    val clearedCells = mutableListOf<ClearedCell>()
    var bottlesCollected = 0
    var stopwatchesCollected = 0
    var sealsBroken = 0

    if (rowSet.isNotEmpty() || colSet.isNotEmpty()) {
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if (r in rowSet || c in colSet) {
                    val cell = nextGrid[r][c]
                    if (cell.obstacle == CellObstacle.PILLAR) continue

                    if (cell.obstacle == CellObstacle.SEAL2) {
                        // Crack 2-hit armored seal down to 1-hit
                        nextGrid[r] = nextGrid[r].toMutableList().also {
                            it[c] = it[c].copy(obstacle = CellObstacle.SEAL1)
                        }
                        clearedCells.add(
                            ClearedCell(r, c, GlassColor.TURQUOISE, wasBottle = false),
                        )
                        continue
                    }

                    if (cell.obstacle == CellObstacle.SEAL1) {
                        sealsBroken++
                        nextGrid[r] = nextGrid[r].toMutableList().also {
                            it[c] = it[c].copy(obstacle = CellObstacle.NONE)
                        }
                        clearedCells.add(
                            ClearedCell(r, c, GlassColor.EMERALD, wasBottle = true),
                        )
                        continue
                    }

                    val wasStopwatch = cell.obstacle == CellObstacle.STOPWATCH
                    if (wasStopwatch) {
                        stopwatchesCollected++
                        nextGrid[r] = nextGrid[r].toMutableList().also {
                            it[c] = it[c].copy(obstacle = CellObstacle.NONE)
                        }
                    }

                    val wasBottle = cell.bottle != null
                    val cellColor = when {
                        wasStopwatch -> GlassColor.TURQUOISE
                        cell.bottle != null -> cell.bottle!!
                        cell.color != null -> cell.color!!
                        else -> piece.color
                    }
                    if (wasBottle) bottlesCollected++

                    clearedCells.add(ClearedCell(r, c, cellColor, wasBottle || wasStopwatch))
                    nextGrid[r] = nextGrid[r].toMutableList().also {
                        it[c] = it[c].copy(color = null, bottle = null, justPlaced = false)
                    }
                }
            }
        }
    }

    // Respawn stopwatch crystals in Blitz if one was collected
    repeat(stopwatchesCollected) {
        nextGrid = spawnStopwatchOnGrid(nextGrid)
    }

    val totalLines = fullRows.size + fullCols.size
    val placementPoints = placedCellCount * 10
    val lineBonus =
        if (totalLines > 0) {
            totalLines * 100 * totalLines * max(1, nextStreak)
        } else {
            0
        }
    val bottleBonus = bottlesCollected * 250 + sealsBroken * 150 + stopwatchesCollected * 150

    return PlacementOutcome(
        nextGrid = nextGrid.map { it.toList() },
        clearedCells = clearedCells,
        rowsCleared = fullRows.size,
        colsCleared = fullCols.size,
        bottlesCollected = bottlesCollected,
        stopwatchesCollected = stopwatchesCollected,
        sealsBroken = sealsBroken,
        pointsEarned = ((placementPoints + lineBonus + bottleBonus) * scoreMultiplier).toInt(),
    )
}
