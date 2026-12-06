package com.glassblast.app.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

/**
 * Restrained corner radii shared across every screen, panel, control and cell.
 * Small enough that internal content is never clipped by its container.
 */
object Radii {
    /** Small badges, quota chips and tile labels. */
    val badge = 4.dp

    /** Chips, tags, hint banners and count overlays. */
    val chip = 6.dp

    /** Buttons, icon buttons, toggles, stat tiles and grid cells. */
    val control = 8.dp

    /** Panels, dialog cards, trays and dock slots. */
    val panel = 10.dp

    /** The gameplay board pedestal. */
    val board = 12.dp
}

val BadgeShape = RoundedCornerShape(Radii.badge)
val ChipShape = RoundedCornerShape(Radii.chip)
val ControlShape = RoundedCornerShape(Radii.control)
val PanelShape = RoundedCornerShape(Radii.panel)
val BoardShape = RoundedCornerShape(Radii.board)
val CellShape = RoundedCornerShape(Radii.badge)
val GridWellShape = RoundedCornerShape(Radii.control)
val PillShape = RoundedCornerShape(50)
