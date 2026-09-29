package org.mejdi14.gallery.bottombar

import androidx.compose.runtime.Immutable

@Immutable
data class GalleryBarItemVisualState(
    val selected: Boolean,
    val hovered: Boolean,
    val selectionProgress: Float,
)
