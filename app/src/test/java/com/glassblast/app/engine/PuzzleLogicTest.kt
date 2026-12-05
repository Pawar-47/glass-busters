package com.glassblast.app.engine

import com.glassblast.app.model.AlchemyQuota
import com.glassblast.app.model.CellObstacle
import com.glassblast.app.model.GameMode
import com.glassblast.app.model.GlassColor
import com.glassblast.app.model.GridCell
import com.glassblast.app.model.TrayPiece
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PuzzleLogicTest {
    private val dotShape = PIECE_SHAPES.first { it.id == "dot-1" }
    private val barShape = PIECE_SHAPES.first { it.id == "bar-3h" }

    private fun dot(color: GlassColor) = TrayPiece(uid = "test-dot", shape = dotShape, color = color)

    private fun mutableGrid(): MutableList<MutableList<GridCell>> =
        createEmptyGrid().map { it.toMutableList() }.toMutableList()

    private fun MutableList<MutableList<GridCell>>.paint(
        row: Int,
        col: Int,
        color: GlassColor,
    ) {
        this[row][col] = this[row][col].copy(color = color)
    }

    @Test
    fun placementWithoutLinesOnlyScoresTheCells() {
        val outcome = applyPiecePlacement(createEmptyGrid(), dot(GlassColor.RUBY), 0, 0, nextStreak = 1)

        assertEquals(0, outcome.rowsCleared)
        assertEquals(0, outcome.colsCleared)
        assertTrue(outcome.clearedCells.isEmpty())
        assertEquals(10, outcome.pointsEarned)
        assertEquals(GlassColor.RUBY, outcome.nextGrid[0][0].color)
        assertTrue(outcome.nextGrid[0][0].justPlaced)
    }

    @Test
    fun fullRowClearsAndHarvestsItsBottle() {
        val grid = mutableGrid()
        for (col in 0 until 7) grid.paint(0, col, GlassColor.RUBY)
        grid[0][3] = grid[0][3].copy(bottle = GlassColor.GOLD)

        val outcome = applyPiecePlacement(
            grid = grid.map { it.toList() },
            piece = dot(GlassColor.RUBY),
            startRow = 0,
            startCol = 7,
            nextStreak = 2,
        )

        assertEquals(1, outcome.rowsCleared)
        assertEquals(0, outcome.colsCleared)
        assertEquals(8, outcome.clearedCells.size)
        assertEquals(1, outcome.bottlesCollected)
        assertTrue(outcome.pointsEarned >= 210)
        for (col in 0 until GRID_SIZE) {
            assertNull(outcome.nextGrid[0][col].color)
            assertNull(outcome.nextGrid[0][col].bottle)
        }
    }

    @Test
    fun previewPredictsTheRowThatWillClear() {
        val grid = mutableGrid()
        for (col in 0 until 7) grid.paint(0, col, GlassColor.SAPPHIRE)

        val preview = previewPlacementClears(grid.map { it.toList() }, dotShape, 0, 7)

        assertTrue(preview.rowsToClear.contains(0))
        assertTrue(preview.colsToClear.isEmpty())
    }

    @Test
    fun pillarsAndOccupiedCellsBlockPlacement() {
        val grid = mutableGrid()
        grid[0][0] = grid[0][0].copy(obstacle = CellObstacle.PILLAR)
        grid[0][1] = grid[0][1].copy(color = GlassColor.GOLD)

        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 0))
        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 1))
        assertFalse(canPlacePiece(grid.map { it.toList() }, barShape, 0, 6))
        assertTrue(canPlacePiece(grid.map { it.toList() }, dotShape, 7, 7))
    }

    @Test
    fun questBoardPlacesExactlyItsBottleGoal() {
        val setup = createBoardForMode(GameMode.QUEST, 1)
        val bottles = setup.grid.sumOf { row -> row.count { it.bottle != null } }

        assertEquals(setup.bottleGoal, bottles)
        assertTrue(setup.bottleGoal >= 2)
        assertTrue(setup.activePalette.isNotEmpty())
    }

    @Test
    fun blitzBoardSeedsTwoBonusStopwatches() {
        val setup = createBoardForMode(GameMode.BLITZ, 1)
        val stopwatches = setup.grid.sumOf { row ->
            row.count { it.obstacle == CellObstacle.STOPWATCH }
        }

        assertEquals(2, stopwatches)
    }

    @Test
    fun vaultBoardCarriesSealsAndAMoveCap() {
        val setup = createBoardForMode(GameMode.VAULT, 1)

        assertTrue(setup.sealsTotal > 0)
        assertTrue(setup.movesLimit >= 16)
        assertEquals(setup.sealsTotal, countVaultRemainingTargets(setup.grid))
    }

    @Test
    fun alchemyStageHasThreeQuotasAndStarterCrystals() {
        val setup = createAlchemyStage(1)

        assertEquals(3, setup.quotas.size)
        assertTrue(setup.movesLimit >= 18)
        assertTrue(setup.grid.any { row -> row.any { it.color != null } })
        assertTrue(setup.quotas.all { it.target >= 8 })
    }

    @Test
    fun sixClusterTriggersPrismaticNova() {
        val grid = mutableGrid()
        val starters = listOf(2 to 3, 2 to 4, 2 to 5, 3 to 3, 3 to 4)
        for ((row, col) in starters) grid.paint(row, col, GlassColor.GOLD)

        val outcome = applyAlchemyPlacement(
            grid = grid.map { it.toList() },
            piece = dot(GlassColor.GOLD),
            startRow = 3,
            startCol = 5,
            quotas = listOf(AlchemyQuota(GlassColor.GOLD, target = 10)),
            nextStreak = 2,
        )

        assertTrue(outcome.triggeredNova)
        assertTrue(outcome.clearedCells.size >= 6)
        assertTrue(outcome.maxClusterSize >= 6)
        assertTrue(outcome.nextQuotas.first().cleared > 0)
        assertNull(outcome.nextGrid[3][5].color)
    }

    @Test
    fun trayGenerationAlwaysDealsThreePieces() {
        val questTray = generateTrayPieces(createEmptyGrid(), GameMode.QUEST)
        val alchemyTray = generateTrayPieces(createEmptyGrid(), GameMode.ALCHEMY)

        assertEquals(3, questTray.size)
        assertEquals(3, alchemyTray.size)
        assertTrue(questTray.none { it.used })
        assertTrue(alchemyTray.none { it.used })
    }

    @Test
    fun alchemyTrayPiecesFitWhenTheBoardIsEmpty() {
        val tray = generateTrayPieces(createEmptyGrid(), GameMode.ALCHEMY)
        assertTrue(hasAnyValidMove(createEmptyGrid(), tray))
    }
}
