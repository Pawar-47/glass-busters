package com.glassblast.app.ui

import java.util.Locale

/** Thousands-grouped integer, matching the locale formatting of the original score displays. */
fun Int.grouped(): String = String.format(Locale.US, "%,d", this)

/** Thousands-grouped integer for values that arrive as plain numbers. */
fun groupedOf(value: Int): String = value.grouped()
