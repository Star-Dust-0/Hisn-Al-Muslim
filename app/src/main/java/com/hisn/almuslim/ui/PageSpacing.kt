package com.hisn.almuslim.ui

import androidx.compose.ui.unit.dp

/**
 * One UI page-title top spacing.
 *
 * A One UI page starts its first block 72dp below the top of the window: that is the
 * `android:paddingTop="72dp"` on the scroll content of the oneui-kit demo page, the
 * reference layout for a page whose first block is the large title. Measured on the
 * reference emulator (Pixel 6, API 34, 48dp status bar) it leaves 24dp of air between
 * the status bar and that block, so the tab screens pad their large title by this much
 * below the status-bar inset instead of the plain list padding.
 */
val OneUiPageTitleTop = 24.dp
