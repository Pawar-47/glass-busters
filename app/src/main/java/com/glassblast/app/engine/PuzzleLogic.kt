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
    PieceShape(
        "bar-5v",
        "1x5 Prism",
        listOf(listOf(1), listOf(1), listOf(1), listOf(1), listOf(1)),
    ),
    PieceShape("sq-2", "2x2 Cube", listOf(listOf(1, 1), listOf(1, 1))),
    PieceShape("sq-3", "3x3 Block", listOf(listOf(1, 1, 1), listOf(1, 1, 1), listOf(1, 1, 1))),
    PieceShape("corner-2a", "Mini L", listOf(listOf(1, 0), listOf(1, 1))),
    PieceShape("corner-2b", "Mini J", listOf(listOf(0, 1), listOf(1, 1))),
    PieceShape("corner-2c", "Mini Corner", listOf(listOf(1, 1), listOf(1, 0))),
    PieceShape("L-3a", "L-Prism", listOf(listOf(1, 0), listOf(1, 0), listOf(1, 1))),
    PieceShape("L-3b", "J-Prism", listOf(listOf(0, 1), listOf(0, 1), listOf(1, 1))),
    PieceShape("T-3", "T-Crown", listOf(listOf(1, 1, 1), listOf(0, 1, 0))),
    PieceShape("Z-3", "Z-Zig", listOf(listOf(1, 1, 0), listOf(0, 1, 1))),
    PieceShape(
        "big-L",
        "Grand Corner",
        listOf(listOf(1, 0, 0), listOf(1, 0, 0), listOf(1, 1, 1)),
    ),
)

/** Extra options used when dealing a fresh tray. */
data class TrayOptions(
    val feverActive: Boolean = false,
    val includeRainbowBomb: Boolean = false,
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

data class BottleHarvest(val row: Int, val col: Int, val color: GlassColor)

private data class ColorCluster(val color: GlassColor, val cells: List<Pair<Int, Int>>)

fun createEmptyGrid(): List<List<GridCell>> = List(GRID_SIZE) {
    List(GRID_SIZE) { GridCell() }
}

fun cloneGrid(grid: List<List<GridCell>>): List<List<GridCell>> =
    grid.map { row -> row.toList() }

private fun mutableGrid(grid: List<List<GridCell>>): MutableList<MutableList<GridCell>> =
    grid.map { it.toMutableList() }.toMutableList()

private fun mutableEmptyGrid(): MutableList<MutableList<GridCell>> =
    mutableGrid(createEmptyGrid())

private fun freeze(grid: List<List<GridCell>>): List<List<GridCell>> =
    grid.map { it.toList() }

fun countPieceCells(shape: PieceShape): Int = shape.cellCount()

fun isCellBlockedForPlacement(cell: GridCell): Boolean = cell.isBlockedForPlacement

fun isCellFilledForLine(cell: GridCell): Boolean = cell.isFilledForLine

fun canPlacePiece(
    grid: List<List<GridCell>>,
    shape: PieceShape,
    startRow: Int,
    startCol: Int,
): Boolean {
    val rows = shape.rows
    val cols = shape.cols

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
    val rows = shape.rows
    val cols = shape.cols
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

fun generateTrayPieces(
    grid: List<List<GridCell>>,
    mode: GameMode = GameMode.QUEST,
    activePalette: List<GlassColor> = GLASS_COLORS,
    options: TrayOptions = TrayOptions(),
): List<TrayPiece> {
    if (mode == GameMode.ALCHEMY) {
        return generateCascadeTray(grid, activePalette)
    }

    val pieces = mutableListOf<TrayPiece>()
    val smallShapes = PIECE_SHAPES.filter { it.cellCount() <= 3 }
    val feverShapes = PIECE_SHAPES.filter {
        it.cellCount() <= 4 && it.id != "bar-4h" && it.id != "bar-4v"
    }

    val basePool =
        if (mode == GameMode.BLITZ && options.feverActive) {
            feverShapes
        } else if (mode == GameMode.BLITZ || mode == GameMode.VAULT) {
            PIECE_SHAPES.filter {
                it.id != "sq-3" && it.id != "big-L" && it.id != "bar-5h" && it.id != "bar-5v"
            }
        } else {
            PIECE_SHAPES.filter { it.id != "sq-3" && it.id != "big-L" }
        }

    for (i in 0 until 3) {
        if (i == 1 && options.includeRainbowBomb) {
            pieces.add(
                TrayPiece(
                    uid = nextUid(),
                    shape = PIECE_SHAPES[0],
                    color = GlassColor.GOLD,
                    isRainbowBomb = true,
                ),
            )
            continue
        }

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
   PRISM CASCADE ENGINE (Gravity Drop + Multi-Wave Chain Avalanches)
   ============================================================================ */

private val CASCADE_SHAPES: List<PieceShape> = PIECE_SHAPES.filter {
    it.cellCount() <= 4 && it.id != "bar-4h" && it.id != "bar-4v"
}

fun generateCascadeTray(
    grid: List<List<GridCell>>,
    palette: List<GlassColor>,
): List<TrayPiece> {
    val pieces = mutableListOf<TrayPiece>()
    for (i in 0 until 3) {
        val shape = CASCADE_SHAPES[Random.nextInt(CASCADE_SHAPES.size)]
        val primary = randomColor(palette)
        val secondary = randomColor(palette)
        val multiColor = shape.cellCount() >= 2 && Random.nextDouble() < 0.6

        val cellColors: List<List<GlassColor?>> = shape.matrix.mapIndexed { r, row ->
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

fun applyGravity(grid: List<List<GridCell>>): List<List<GridCell>> {
    val next = mutableGrid(grid)
    for (c in 0 until GRID_SIZE) {
        val stack = mutableListOf<GlassColor>()
        for (r in GRID_SIZE - 1 downTo 0) {
            val columnColor = next[r][c].color
            if (columnColor != null) {
                stack.add(columnColor)
                next[r][c] = next[r][c].copy(color = null, justPlaced = false)
            }
        }
        var writeRow = GRID_SIZE - 1
        for (color in stack) {
            next[writeRow][c] = next[writeRow][c].copy(color = color)
            writeRow--
        }
    }
    return freeze(next)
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
            if (nr in 0 until GRID_SIZE &&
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

private fun findAllClusters(
    grid: List<List<GridCell>>,
    minSize: Int = 4,
): List<ColorCluster> {
    val seen = mutableSetOf<String>()
    val clusters = mutableListOf<ColorCluster>()

    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            val color = grid[r][c].color ?: continue
            val key = "$r-$c"
            if (key in seen) continue
            val cells = findColorCluster(grid, r, c, color)
            cells.forEach { (cr, cc) -> seen.add("$cr-$cc") }
            if (cells.size >= minSize) {
                clusters.add(ColorCluster(color, cells))
            }
        }
    }
    return clusters
}

data class CascadeSetup(
    val grid: List<List<GridCell>>,
    val quotas: List<AlchemyQuota>,
    val activePalette: List<GlassColor>,
    val movesLimit: Int,
)

fun createCascadeStage(stage: Int): CascadeSetup {
    var grid = mutableEmptyGrid()
    val paletteCount = min(3 + (stage - 1) / 2, 5)
    val offset = stage % GLASS_COLORS.size
    val rotated = GLASS_COLORS.drop(offset) + GLASS_COLORS.take(offset)
    val activePalette = rotated.take(paletteCount)

    val targetPerColor = min(10 + (stage - 1) * 3, 20)
    val quotas = activePalette.take(3).map { color ->
        AlchemyQuota(color = color, target = targetPerColor, cleared = 0)
    }

    // Seed settled bottom-row crystal beds without pre-forming 4+ matches
    val rowsToSeed = 2
    for (r in (GRID_SIZE - rowsToSeed) until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            if (Random.nextDouble() < 0.72) {
                val candidate = randomColor(activePalette)
                grid[r][c] = grid[r][c].copy(color = candidate)
            }
        }
    }
    grid = mutableGrid(applyGravity(freeze(grid)))

    // Break any accidental starter clusters of 4+
    for (cluster in findAllClusters(freeze(grid), 4)) {
        val (r, c) = cluster.cells[0]
        val alt = activePalette.firstOrNull { it != cluster.color } ?: activePalette[0]
        grid[r][c] = grid[r][c].copy(color = alt)
    }

    val movesLimit = max(20, 25 - (stage - 1) / 2)
    return CascadeSetup(
        grid = freeze(grid),
        quotas = quotas,
        activePalette = activePalette,
        movesLimit = movesLimit,
    )
}

fun previewCascadeMatches(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
): Set<String> {
    val virtual = mutableGrid(grid)
    for (r in 0 until piece.shape.rows) {
        for (c in 0 until piece.shape.cols) {
            if (piece.shape.matrix[r][c] == 1) {
                val vr = startRow + r
                val vc = startCol + c
                virtual[vr][vc] = virtual[vr][vc].copy(color = piece.colorAt(r, c))
            }
        }
    }
    val settled = applyGravity(freeze(virtual))
    val highlighted = mutableSetOf<String>()
    for (cluster in findAllClusters(settled, 4)) {
        cluster.cells.forEach { (r, c) -> highlighted.add("$r-$c") }
    }
    return highlighted
}

data class CascadeWave(
    val waveIndex: Int,
    val clearedCells: List<ClearedCell>,
    val gridBeforeClear: List<List<GridCell>>,
    val gridAfterGravity: List<List<GridCell>>,
    val clusterCount: Int,
    val maxClusterSize: Int,
    val triggeredNova: Boolean,
    val pointsEarned: Int,
)

data class CascadeOutcome(
    val settledInitialGrid: List<List<GridCell>>,
    val finalGrid: List<List<GridCell>>,
    val waves: List<CascadeWave>,
    val nextQuotas: List<AlchemyQuota>,
    val totalCleared: Int,
    val totalPoints: Int,
)

fun applyCascadePlacement(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
    quotas: List<AlchemyQuota>,
    baseStreak: Int,
): CascadeOutcome {
    val placed = mutableGrid(grid)
    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            placed[r][c] = placed[r][c].copy(justPlaced = false, clearing = false)
        }
    }

    var placedCellCount = 0
    for (r in 0 until piece.shape.rows) {
        for (c in 0 until piece.shape.cols) {
            if (piece.shape.matrix[r][c] == 1) {
                val tr = startRow + r
                val tc = startCol + c
                placed[tr][tc] = placed[tr][tc].copy(color = piece.colorAt(r, c))
                placedCellCount++
            }
        }
    }

    val settledInitialGrid = applyGravity(freeze(placed))
    var curGrid = mutableGrid(settledInitialGrid)
    val nextQuotas = quotas.map { it.copy() }.toMutableList()
    val waves = mutableListOf<CascadeWave>()
    var totalCleared = 0
    var totalPoints = placedCellCount * 10

    var waveIndex = 1
    while (waveIndex <= 8) {
        val clusters = findAllClusters(freeze(curGrid), 4)
        if (clusters.isEmpty()) break

        val toClear = linkedMapOf<String, ClearedCell>()
        var maxClusterSize = 0
        var triggeredNova = false

        for (cluster in clusters) {
            maxClusterSize = max(maxClusterSize, cluster.cells.size)
            cluster.cells.forEach { (r, c) ->
                toClear["$r-$c"] = ClearedCell(r, c, cluster.color, false)
            }

            if (cluster.cells.size >= 6) {
                triggeredNova = true
                val (anchorR, anchorC) = cluster.cells[cluster.cells.size / 2]
                for (dr in -1..1) {
                    for (dc in -1..1) {
                        val nr = anchorR + dr
                        val nc = anchorC + dc
                        if (nr in 0 until GRID_SIZE && nc in 0 until GRID_SIZE) {
                            val adjacentColor = curGrid[nr][nc].color
                            if (adjacentColor != null) {
                                toClear["$nr-$nc"] = ClearedCell(nr, nc, adjacentColor, false)
                            }
                        }
                    }
                }
            }
        }

        val gridBeforeClear = freeze(curGrid)
        val clearedCells = mutableListOf<ClearedCell>()

        for (item in toClear.values) {
            clearedCells.add(item.copy(wasBottle = triggeredNova))
            curGrid[item.row][item.col] = curGrid[item.row][item.col].copy(color = null)

            val quotaIndex = nextQuotas.indexOfFirst { it.color == item.color }
            if (quotaIndex >= 0) {
                val quota = nextQuotas[quotaIndex]
                nextQuotas[quotaIndex] =
                    quota.copy(cleared = min(quota.target, quota.cleared + 1))
            }
        }

        val gridAfterGravity = applyGravity(freeze(curGrid))
        val wavePoints =
            clearedCells.size * 45 * waveIndex * max(1, baseStreak) +
                (if (triggeredNova) 250 else 0)

        waves.add(
            CascadeWave(
                waveIndex = waveIndex,
                clearedCells = clearedCells,
                gridBeforeClear = gridBeforeClear,
                gridAfterGravity = gridAfterGravity,
                clusterCount = clusters.size,
                maxClusterSize = maxClusterSize,
                triggeredNova = triggeredNova,
                pointsEarned = wavePoints,
            ),
        )

        totalCleared += clearedCells.size
        totalPoints += wavePoints
        curGrid = mutableGrid(gridAfterGravity)
        waveIndex++
    }

    return CascadeOutcome(
        settledInitialGrid = settledInitialGrid,
        finalGrid = freeze(curGrid),
        waves = waves,
        nextQuotas = nextQuotas,
        totalCleared = totalCleared,
        totalPoints = totalPoints,
    )
}

/* ============================================================================
   LEVEL & BOARD SETUPS FOR ALL 5 MODES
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
    val lasers: List<Pair<Int, Int>>,
    val moves: Int,
)

private val VAULT_TEMPLATES: List<VaultTemplate> = listOf(
    VaultTemplate(
        pillars = listOf(0 to 0, 0 to 7, 7 to 0, 7 to 7),
        seals = listOf(2 to 3, 2 to 4, 5 to 3, 5 to 4),
        bottles = listOf(3 to 2, 4 to 5),
        lasers = listOf(3 to 4),
        moves = 15,
    ),
    VaultTemplate(
        pillars = listOf(3 to 3, 3 to 4, 4 to 3, 4 to 4),
        seals = listOf(1 to 3, 1 to 4, 6 to 3, 6 to 4, 3 to 1, 4 to 6),
        bottles = listOf(2 to 2, 5 to 5),
        lasers = listOf(2 to 5, 5 to 2),
        moves = 16,
    ),
    VaultTemplate(
        pillars = listOf(1 to 1, 1 to 6, 6 to 1, 6 to 6),
        seals = listOf(2 to 4, 3 to 2, 4 to 5, 5 to 3, 3 to 5, 4 to 2),
        bottles = listOf(0 to 4, 7 to 3, 3 to 3),
        lasers = listOf(4 to 4),
        moves = 17,
    ),
    VaultTemplate(
        pillars = listOf(2 to 2, 2 to 5, 5 to 2, 5 to 5, 0 to 3, 7 to 4),
        seals = listOf(1 to 3, 1 to 4, 3 to 1, 4 to 6, 6 to 3, 6 to 4, 3 to 4, 4 to 3),
        bottles = listOf(0 to 0, 7 to 7, 3 to 3),
        lasers = listOf(1 to 1, 6 to 6),
        moves = 18,
    ),
)

fun countVaultRemainingTargets(grid: List<List<GridCell>>): Int {
    var count = 0
    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            val cell = grid[r][c]
            if (cell.bottle != null ||
                cell.obstacle == CellObstacle.SEAL2 ||
                cell.obstacle == CellObstacle.SEAL1
            ) {
                count++
            }
        }
    }
    return count
}

fun spawnSpecialCrystal(
    grid: List<List<GridCell>>,
    type: CellObstacle,
): List<List<GridCell>> {
    val next = mutableGrid(grid)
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
        next[r][c] = next[r][c].copy(obstacle = type)
    }
    return freeze(next)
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
        val grid = mutableEmptyGrid()
        grid[2][2] = grid[2][2].copy(obstacle = CellObstacle.STOPWATCH)
        grid[5][5] = grid[5][5].copy(obstacle = CellObstacle.STOPWATCH)
        grid[3][4] = grid[3][4].copy(obstacle = CellObstacle.LASER)
        grid[2][0] = grid[2][0].copy(color = GlassColor.RUBY)
        grid[2][7] = grid[2][7].copy(color = GlassColor.TURQUOISE)
        grid[5][1] = grid[5][1].copy(color = GlassColor.GOLD)
        grid[5][6] = grid[5][6].copy(color = GlassColor.SAPPHIRE)
        return ModeBoardSetup(
            grid = freeze(grid),
            bottleGoal = 0,
            sealsTotal = 0,
            movesLimit = 0,
            quotas = emptyList(),
            activePalette = GLASS_COLORS,
        )
    }

    if (mode == GameMode.ALCHEMY) {
        val setup = createCascadeStage(stage)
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
        val grid = mutableEmptyGrid()
        val template = VAULT_TEMPLATES[(stage - 1) % VAULT_TEMPLATES.size]
        for ((r, c) in template.pillars) {
            grid[r][c] = grid[r][c].copy(obstacle = CellObstacle.PILLAR)
        }
        for ((r, c) in template.seals) {
            grid[r][c] = grid[r][c].copy(obstacle = CellObstacle.SEAL2)
        }
        for ((r, c) in template.lasers) {
            grid[r][c] = grid[r][c].copy(obstacle = CellObstacle.LASER)
        }
        template.bottles.forEachIndexed { index, (r, c) ->
            grid[r][c] = grid[r][c].copy(
                bottle = GLASS_COLORS[(stage + index) % GLASS_COLORS.size],
            )
        }
        val snapshot = freeze(grid)
        return ModeBoardSetup(
            grid = snapshot,
            bottleGoal = template.bottles.size,
            sealsTotal = countVaultRemainingTargets(snapshot),
            movesLimit = template.moves + if (stage > 4) 2 else 0,
            quotas = emptyList(),
            activePalette = GLASS_COLORS,
        )
    }

    // Elixir Quest (Signature Mode)
    val grid = mutableEmptyGrid()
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
        val freezeIt = stage >= 3 && placedBottles < min(2, (stage - 1) / 2)
        grid[r][c] = grid[r][c].copy(bottle = color, iceLocked = freezeIt)
        chosenRows.add(r)
        chosenCols.add(c)
        placedBottles++
    }

    for ((r, c) in candidates) {
        if (placedBottles >= bottleGoal) break
        if (grid[r][c].bottle == null) {
            val color = GLASS_COLORS[(stage + placedBottles) % GLASS_COLORS.size]
            grid[r][c] = grid[r][c].copy(bottle = color)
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
            grid[r][c] = grid[r][c].copy(color = randomColor())
            added++
        }
    }

    return ModeBoardSetup(
        grid = freeze(grid),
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

fun previewPlacementClears(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
): LinePreviewResult {
    if (piece.isRainbowBomb) {
        return LinePreviewResult(
            rowsToClear = listOf(startRow),
            colsToClear = listOf(startCol),
            bottlesToHarvest = emptyList(),
        )
    }

    val virtualFilled = grid.map { row ->
        row.map { cell -> isCellFilledForLine(cell) }.toMutableList()
    }.toMutableList()

    for (r in 0 until piece.shape.rows) {
        for (c in 0 until piece.shape.cols) {
            if (piece.shape.matrix[r][c] == 1) {
                virtualFilled[startRow + r][startCol + c] = true
            }
        }
    }

    val rowsToClear = mutableListOf<Int>()
    val colsToClear = mutableListOf<Int>()

    for (r in 0 until GRID_SIZE) {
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
    val lasersFired: Int,
    val splashTriggered: Boolean,
    val pointsEarned: Int,
)

private class HitCounters {
    var bottlesCollected = 0
    var stopwatchesCollected = 0
    var sealsBroken = 0
    val lasersToFire = mutableListOf<Pair<Int, Int>>()
    val splashOrigins = mutableListOf<Pair<Int, Int>>()
}

private fun hitCellByBlast(
    nextGrid: MutableList<MutableList<GridCell>>,
    r: Int,
    c: Int,
    fallbackColor: GlassColor,
    clearedCells: MutableList<ClearedCell>,
    counters: HitCounters,
    visitedKeys: MutableSet<String>,
) {
    val key = "$r-$c"
    if (key in visitedKeys) return
    visitedKeys.add(key)

    val cell = nextGrid[r][c]
    if (cell.obstacle == CellObstacle.PILLAR) return

    if (cell.obstacle == CellObstacle.SEAL2) {
        nextGrid[r][c] = cell.copy(obstacle = CellObstacle.SEAL1)
        clearedCells.add(ClearedCell(r, c, GlassColor.TURQUOISE, wasBottle = false))
        return
    }

    if (cell.obstacle == CellObstacle.SEAL1) {
        counters.sealsBroken++
        nextGrid[r][c] = cell.copy(obstacle = CellObstacle.NONE)
        clearedCells.add(ClearedCell(r, c, GlassColor.EMERALD, wasBottle = true))
        return
    }

    if (cell.obstacle == CellObstacle.LASER) {
        nextGrid[r][c] = cell.copy(obstacle = CellObstacle.NONE)
        counters.lasersToFire.add(r to c)
        clearedCells.add(ClearedCell(r, c, GlassColor.AMETHYST, wasBottle = true))
        return
    }

    if (cell.obstacle == CellObstacle.STOPWATCH) {
        counters.stopwatchesCollected++
        nextGrid[r][c] = cell.copy(obstacle = CellObstacle.NONE)
        clearedCells.add(ClearedCell(r, c, GlassColor.TURQUOISE, wasBottle = true))
        return
    }

    val bottle = cell.bottle
    if (bottle != null) {
        if (cell.iceLocked) {
            // Thaw the ice shield first!
            nextGrid[r][c] = cell.copy(iceLocked = false)
            clearedCells.add(ClearedCell(r, c, GlassColor.TURQUOISE, wasBottle = false))
            return
        }
        counters.bottlesCollected++
        counters.splashOrigins.add(r to c)
        clearedCells.add(ClearedCell(r, c, bottle, wasBottle = true))
        nextGrid[r][c] = cell.copy(bottle = null, color = null)
        return
    }

    if (cell.color != null) {
        clearedCells.add(ClearedCell(r, c, cell.color ?: fallbackColor, wasBottle = false))
        nextGrid[r][c] = cell.copy(color = null, justPlaced = false)
    }
}

fun applyPiecePlacement(
    grid: List<List<GridCell>>,
    piece: TrayPiece,
    startRow: Int,
    startCol: Int,
    nextStreak: Int,
    scoreMultiplier: Double = 1.0,
): PlacementOutcome {
    var nextGrid = mutableGrid(grid)
    for (r in 0 until GRID_SIZE) {
        for (c in 0 until GRID_SIZE) {
            nextGrid[r][c] = nextGrid[r][c].copy(justPlaced = false, clearing = false)
        }
    }

    var placedCellCount = 0
    for (r in 0 until piece.shape.rows) {
        for (c in 0 until piece.shape.cols) {
            if (piece.shape.matrix[r][c] == 1) {
                val tr = startRow + r
                val tc = startCol + c
                nextGrid[tr][tc] = nextGrid[tr][tc].copy(color = piece.color, justPlaced = true)
                placedCellCount++
            }
        }
    }

    val clearedCells = mutableListOf<ClearedCell>()
    val counters = HitCounters()
    val visitedKeys = mutableSetOf<String>()

    // Special Wild Rainbow Bomb: blasts a 3x3 + row & column cross!
    if (piece.isRainbowBomb) {
        for (dr in -1..1) {
            for (dc in -1..1) {
                val nr = startRow + dr
                val nc = startCol + dc
                if (nr in 0 until GRID_SIZE && nc in 0 until GRID_SIZE) {
                    hitCellByBlast(
                        nextGrid, nr, nc, piece.color, clearedCells, counters, visitedKeys,
                    )
                }
            }
        }
        for (c in 0 until GRID_SIZE) {
            hitCellByBlast(
                nextGrid, startRow, c, piece.color, clearedCells, counters, visitedKeys,
            )
        }
        for (r in 0 until GRID_SIZE) {
            hitCellByBlast(
                nextGrid, r, startCol, piece.color, clearedCells, counters, visitedKeys,
            )
        }

        val pointsEarned =
            ((250 + clearedCells.size * 45) * max(1, nextStreak) * scoreMultiplier).toInt()

        return PlacementOutcome(
            nextGrid = freeze(nextGrid),
            clearedCells = clearedCells,
            rowsCleared = 1,
            colsCleared = 1,
            bottlesCollected = counters.bottlesCollected,
            stopwatchesCollected = counters.stopwatchesCollected,
            sealsBroken = counters.sealsBroken,
            lasersFired = 1,
            splashTriggered = true,
            pointsEarned = pointsEarned,
        )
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

    if (rowSet.isNotEmpty() || colSet.isNotEmpty()) {
        for (r in 0 until GRID_SIZE) {
            for (c in 0 until GRID_SIZE) {
                if (r in rowSet || c in colSet) {
                    hitCellByBlast(
                        nextGrid, r, c, piece.color, clearedCells, counters, visitedKeys,
                    )
                }
            }
        }
    }

    // Trigger Cross-Laser Prisms!
    var lasersFired = 0
    while (counters.lasersToFire.isNotEmpty()) {
        val (laserRow, laserCol) = counters.lasersToFire.removeAt(0)
        lasersFired++
        for (c in 0 until GRID_SIZE) {
            hitCellByBlast(
                nextGrid, laserRow, c, GlassColor.AMETHYST, clearedCells, counters, visitedKeys,
            )
        }
        for (r in 0 until GRID_SIZE) {
            hitCellByBlast(
                nextGrid, r, laserCol, GlassColor.AMETHYST, clearedCells, counters, visitedKeys,
            )
        }
    }

    // Trigger the Elixir Bottle '+' splash on neighbouring colour blocks!
    var splashTriggered = false
    for ((bottleRow, bottleCol) in counters.splashOrigins) {
        for (dir in listOf(1 to 0, -1 to 0, 0 to 1, 0 to -1)) {
            val nr = bottleRow + dir.first
            val nc = bottleCol + dir.second
            if (nr in 0 until GRID_SIZE &&
                nc in 0 until GRID_SIZE &&
                nextGrid[nr][nc].color != null
            ) {
                splashTriggered = true
                hitCellByBlast(
                    nextGrid, nr, nc, GlassColor.GOLD, clearedCells, counters, visitedKeys,
                )
            }
        }
    }

    repeat(counters.stopwatchesCollected) {
        nextGrid = mutableGrid(spawnSpecialCrystal(freeze(nextGrid), CellObstacle.STOPWATCH))
    }
    if (lasersFired > 0 && Random.nextDouble() < 0.75) {
        nextGrid = mutableGrid(spawnSpecialCrystal(freeze(nextGrid), CellObstacle.LASER))
    }

    val totalLines = fullRows.size + fullCols.size
    val placementPoints = placedCellCount * 10
    val lineBonus = if (totalLines > 0) totalLines * 100 * totalLines * max(1, nextStreak) else 0
    val specialBonus =
        counters.bottlesCollected * 250 +
            counters.sealsBroken * 160 +
            counters.stopwatchesCollected * 150 +
            lasersFired * 180 +
            (if (splashTriggered) 80 else 0)

    return PlacementOutcome(
        nextGrid = freeze(nextGrid),
        clearedCells = clearedCells,
        rowsCleared = fullRows.size,
        colsCleared = fullCols.size,
        bottlesCollected = counters.bottlesCollected,
        stopwatchesCollected = counters.stopwatchesCollected,
        sealsBroken = counters.sealsBroken,
        lasersFired = lasersFired,
        splashTriggered = splashTriggered,
        pointsEarned = ((placementPoints + lineBonus + specialBonus) * scoreMultiplier).toInt(),
    )
}

data class HammerOutcome(
    val nextGrid: List<List<GridCell>>,
    val smashedColor: GlassColor?,
    val didHit: Boolean,
)

fun applyHammerSmash(
    grid: List<List<GridCell>>,
    row: Int,
    col: Int,
): HammerOutcome {
    val cell = grid.getOrNull(row)?.getOrNull(col)
        ?: return HammerOutcome(grid, null, didHit = false)

    val nextGrid = mutableGrid(grid)

    if (cell.obstacle == CellObstacle.SEAL2) {
        nextGrid[row][col] = nextGrid[row][col].copy(obstacle = CellObstacle.SEAL1)
        return HammerOutcome(freeze(nextGrid), GlassColor.TURQUOISE, didHit = true)
    }
    if (cell.obstacle == CellObstacle.SEAL1) {
        nextGrid[row][col] = nextGrid[row][col].copy(obstacle = CellObstacle.NONE)
        return HammerOutcome(freeze(nextGrid), GlassColor.EMERALD, didHit = true)
    }
    if (cell.bottle != null && cell.iceLocked) {
        nextGrid[row][col] = nextGrid[row][col].copy(iceLocked = false)
        return HammerOutcome(freeze(nextGrid), GlassColor.TURQUOISE, didHit = true)
    }
    val color = cell.color
    if (color != null) {
        nextGrid[row][col] = nextGrid[row][col].copy(color = null)
        return HammerOutcome(freeze(nextGrid), color, didHit = true)
    }
    return HammerOutcome(grid, null, didHit = false)
}
