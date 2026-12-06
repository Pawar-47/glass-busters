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

    private fun dot(color: GlassColor) =
        TrayPiece(uid = "test-dot", shape = dotShape, color = color)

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
        val outcome = applyPiecePlacement(createEmptyGrid(), dot(GlassColor.RUBY), 0, 0, 1)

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
    fun pillarsAndOccupiedCellsBlockPlacement() {
        val grid = mutableGrid()
        grid[0][0] = grid[0][0].copy(obstacle = CellObstacle.PILLAR)
        grid[0][1] = grid[0][1].copy(color = GlassColor.GOLD)
        grid[0][2] = grid[0][2].copy(bottle = GlassColor.RUBY, iceLocked = true)
        grid[0][3] = grid[0][3].copy(obstacle = CellObstacle.LASER)

        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 0))
        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 1))
        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 2))
        assertFalse(canPlacePiece(grid.map { it.toList() }, dotShape, 0, 3))
        assertTrue(canPlacePiece(grid.map { it.toList() }, dotShape, 7, 7))
    }

    @Test
    fun gravityStacksColumnsToTheBottom() {
        val grid = mutableGrid()
        grid.paint(0, 2, GlassColor.RUBY)
        grid.paint(3, 2, GlassColor.GOLD)
        grid.paint(1, 5, GlassColor.EMERALD)
        grid.paint(1, 5, GlassColor.SAPPHIRE)

        val settled = applyGravity(grid.map { it.toList() })

        assertEquals(GlassColor.RUBY, settled[6][2].color)
        assertEquals(GlassColor.GOLD, settled[7][2].color)
        assertNull(settled[0][2].color)
        assertEquals(GlassColor.SAPPHIRE, settled[7][5].color)
    }

    @Test
    fun questBoardPlacesItsBottleGoal() {
        val setup = createBoardForMode(GameMode.QUEST, 1)
        val bottles = setup.grid.sumOf { row -> row.count { it.bottle != null } }

        assertEquals(setup.bottleGoal, bottles)
        assertTrue(setup.bottleGoal >= 2)
    }

    @Test
    fun questBoardFreezesBottlesFromLevelThree() {
        val frozen = createBoardForMode(GameMode.QUEST, 3)
            .grid
            .sumOf { row -> row.count { it.iceLocked } }

        assertTrue(frozen >= 1)
    }

    @Test
    fun feverBoardSeedsStopwatchesAndALaser() {
        val setup = createBoardForMode(GameMode.BLITZ, 1)
        val stopwatches = setup.grid.sumOf { row ->
            row.count { it.obstacle == CellObstacle.STOPWATCH }
        }
        val lasers = setup.grid.sumOf { row ->
            row.count { it.obstacle == CellObstacle.LASER }
        }

        assertEquals(2, stopwatches)
        assertEquals(1, lasers)
    }

    @Test
    fun vaultBoardCarriesSealsLasersAndAMoveCap() {
        val setup = createBoardForMode(GameMode.VAULT, 1)
        val lasers = setup.grid.sumOf { row ->
            row.count { it.obstacle == CellObstacle.LASER }
        }

        assertTrue(setup.sealsTotal > 0)
        assertTrue(setup.movesLimit >= 15)
        assertEquals(setup.sealsTotal, countVaultRemainingTargets(setup.grid))
        assertEquals(1, lasers)
    }

    @Test
    fun cascadeStageHasThreeQuotasAndSettledCrystals() {
        val setup = createCascadeStage(1)

        assertEquals(3, setup.quotas.size)
        assertTrue(setup.movesLimit >= 20)
        assertTrue(setup.grid.any { row -> row.any { it.color != null } })
        assertTrue(setup.quotas.all { it.target >= 10 })
        // Starters settle on the bottom two rows after gravity
        for (c in 0 until GRID_SIZE) {
            for (r in 0 until GRID_SIZE - 2) {
                assertNull(setup.grid[r][c].color)
            }
        }
    }

    @Test
    fun cascadePlacementChainsWavesAfterGravity() {
        val grid = mutableGrid()
        for (r in 4..7) grid.paint(r, 2, GlassColor.GOLD)

        val outcome = applyCascadePlacement(
            grid = grid.map { it.toList() },
            piece = dot(GlassColor.GOLD),
            startRow = 3,
            startCol = 2,
            quotas = listOf(AlchemyQuota(GlassColor.GOLD, target = 10)),
            baseStreak = 2,
        )

        assertTrue(outcome.waves.isNotEmpty())
        assertTrue(outcome.totalCleared >= 5)
        assertTrue(outcome.totalPoints > 0)
        assertTrue(outcome.nextQuotas.first().cleared > 0)
        assertEquals(1, outcome.waves.first().waveIndex)
        assertTrue(outcome.finalGrid.none { row -> row.any { it.color == GlassColor.GOLD } })
    }

    @Test
    fun cascadePreviewHighlightsTheClusterThatWillClear() {
        val grid = mutableGrid()
        for (r in 5..7) grid.paint(r, 0, GlassColor.RUBY)

        val preview = previewCascadeMatches(
            grid = grid.map { it.toList() },
            piece = dot(GlassColor.RUBY),
            startRow = 4,
            startCol = 0,
        )

        assertEquals(4, preview.size)
        assertTrue(preview.contains("4-0"))
        assertTrue(preview.contains("7-0"))
    }

    @Test
    fun rainbowBombBlastsThreeByThreeAndCross() {
        val grid = mutableGrid()
        for (c in 0 until GRID_SIZE) grid.paint(2, c, GlassColor.RUBY)
        for (r in 0 until GRID_SIZE) grid.paint(r, 4, GlassColor.SAPPHIRE)

        val outcome = applyPiecePlacement(
            grid = grid.map { it.toList() },
            piece = TrayPiece(
                uid = "bomb",
                shape = dotShape,
                color = GlassColor.GOLD,
                isRainbowBomb = true,
            ),
            startRow = 3,
            startCol = 4,
            nextStreak = 2,
        )

        assertEquals(1, outcome.rowsCleared)
        assertEquals(1, outcome.colsCleared)
        assertEquals(1, outcome.lasersFired)
        assertTrue(outcome.splashTriggered)
        assertTrue(outcome.clearedCells.size >= 9)
        assertTrue(outcome.pointsEarned >= 250)
        assertNull(outcome.nextGrid[3][4].color)
        assertNull(outcome.nextGrid[3][0].color)
        assertNull(outcome.nextGrid[7][4].color)
    }

    @Test
    fun laserFiresItsFullRowAndColumn() {
        val grid = mutableGrid()
        for (c in 0 until GRID_SIZE) {
            if (c != 4) grid.paint(3, c, GlassColor.RUBY)
        }
        grid[3][4] = grid[3][4].copy(obstacle = CellObstacle.LASER)
        grid.paint(6, 4, GlassColor.EMERALD)

        val outcome = applyPiecePlacement(
            grid = grid.map { it.toList() },
            piece = dot(GlassColor.RUBY),
            startRow = 7,
            startCol = 0,
            nextStreak = 1,
        )

        assertEquals(1, outcome.rowsCleared)
        assertTrue(outcome.lasersFired >= 1)
        assertNull(outcome.nextGrid[6][4].color)
        assertNull(outcome.nextGrid[3][4].color)
    }

    @Test
    fun hammerSmashCracksSealsAndThawsIce() {
        val grid = mutableGrid()
        grid[0][0] = grid[0][0].copy(obstacle = CellObstacle.SEAL2)
        grid[0][1] = grid[0][1].copy(obstacle = CellObstacle.SEAL1)
        grid[0][2] = grid[0][2].copy(bottle = GlassColor.RUBY, iceLocked = true)
        grid[0][3] = grid[0][3].copy(color = GlassColor.SAPPHIRE)

        val cracked = applyHammerSmash(grid.map { it.toList() }, 0, 0)
        assertTrue(cracked.didHit)
        assertEquals(CellObstacle.SEAL1, cracked.nextGrid[0][0].obstacle)

        val broken = applyHammerSmash(cracked.nextGrid, 0, 1)
        assertTrue(broken.didHit)
        assertEquals(CellObstacle.NONE, broken.nextGrid[0][1].obstacle)

        val thawed = applyHammerSmash(grid.map { it.toList() }, 0, 2)
        assertTrue(thawed.didHit)
        assertFalse(thawed.nextGrid[0][2].iceLocked)
        assertEquals(GlassColor.RUBY, thawed.nextGrid[0][2].bottle)

        val block = applyHammerSmash(grid.map { it.toList() }, 0, 3)
        assertTrue(block.didHit)
        assertNull(block.nextGrid[0][3].color)
    }

    @Test
    fun trayGenerationAlwaysDealsThreePieces() {
        val questTray = generateTrayPieces(createEmptyGrid(), GameMode.QUEST)
        val cascadeTray = generateTrayPieces(createEmptyGrid(), GameMode.ALCHEMY)

        assertEquals(3, questTray.size)
        assertEquals(3, cascadeTray.size)
        assertTrue(questTray.none { it.used })
        assertTrue(cascadeTray.none { it.used })
    }

    @Test
    fun rainbowBombIsDealtWhenRequested() {
        val tray = generateTrayPieces(
            createEmptyGrid(),
            GameMode.CLASSIC,
            options = TrayOptions(includeRainbowBomb = true),
        )

        assertEquals(1, tray.count { it.isRainbowBomb })
    }
}
