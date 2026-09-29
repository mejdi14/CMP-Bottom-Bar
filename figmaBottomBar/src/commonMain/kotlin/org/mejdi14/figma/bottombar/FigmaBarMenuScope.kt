package org.mejdi14.figma.bottombar

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.ui.graphics.Color

interface FigmaBarMenuScope : ColumnScope {
    val contentColor: Color

    fun dismiss()
}

internal class DefaultFigmaBarMenuScope(
    columnScope: ColumnScope,
    override val contentColor: Color,
    private val onDismiss: () -> Unit,
) : FigmaBarMenuScope, ColumnScope by columnScope {
    override fun dismiss() {
        onDismiss()
    }
}
