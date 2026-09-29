package org.mejdi14.project.data

import kmp_bottom_bar.composeapp.generated.resources.Res
import kmp_bottom_bar.composeapp.generated.resources.figma_code
import kmp_bottom_bar.composeapp.generated.resources.figma_comment
import kmp_bottom_bar.composeapp.generated.resources.figma_cursor
import kmp_bottom_bar.composeapp.generated.resources.figma_design
import kmp_bottom_bar.composeapp.generated.resources.figma_draw
import kmp_bottom_bar.composeapp.generated.resources.figma_frame
import kmp_bottom_bar.composeapp.generated.resources.figma_pen
import kmp_bottom_bar.composeapp.generated.resources.figma_rectangle
import kmp_bottom_bar.composeapp.generated.resources.figma_resources
import kmp_bottom_bar.composeapp.generated.resources.figma_text
import org.mejdi14.core.bottombar.data.BottomBarIcon
import org.mejdi14.core.bottombar.data.BottomBarItemGroup
import org.mejdi14.figma.bottombar.FigmaBarItem
import org.jetbrains.compose.resources.DrawableResource

val figmaDemoGroups = listOf(
    BottomBarItemGroup(
        key = "tools",
        items = listOf(
            figmaItem(Res.drawable.figma_cursor, "Move", hasMenu = true),
            figmaItem(Res.drawable.figma_frame, "Frame", hasMenu = true),
            figmaItem(Res.drawable.figma_rectangle, "Shape", hasMenu = true),
            figmaItem(Res.drawable.figma_pen, "Pen", hasMenu = true),
            figmaItem(Res.drawable.figma_text, "Text"),
            figmaItem(Res.drawable.figma_comment, "Comment", hasMenu = true),
            figmaItem(Res.drawable.figma_resources, "Resources"),
        ),
    ),
    BottomBarItemGroup(
        key = "modes",
        items = listOf(
            figmaItem(Res.drawable.figma_draw, "Draw"),
            figmaItem(Res.drawable.figma_design, "Design"),
            figmaItem(Res.drawable.figma_code, "Dev mode"),
        ),
    ),
)

data class FigmaDemoMenuOption(
    val label: String,
    val shortcut: String,
    val icon: DrawableResource,
)

val figmaDemoMenuOptions = mapOf(
    "Move" to listOf(
        FigmaDemoMenuOption("Move", "V", Res.drawable.figma_cursor),
        FigmaDemoMenuOption("Scale", "K", Res.drawable.figma_frame),
    ),
    "Frame" to listOf(
        FigmaDemoMenuOption("Frame", "F", Res.drawable.figma_frame),
        FigmaDemoMenuOption("Section", "⇧ S", Res.drawable.figma_rectangle),
        FigmaDemoMenuOption("Slice", "S", Res.drawable.figma_pen),
    ),
    "Shape" to listOf(
        FigmaDemoMenuOption("Rectangle", "R", Res.drawable.figma_rectangle),
        FigmaDemoMenuOption("Line", "L", Res.drawable.figma_frame),
        FigmaDemoMenuOption("Arrow", "⇧ L", Res.drawable.figma_cursor),
    ),
    "Pen" to listOf(
        FigmaDemoMenuOption("Pen", "P", Res.drawable.figma_pen),
        FigmaDemoMenuOption("Pencil", "⇧ P", Res.drawable.figma_draw),
    ),
    "Comment" to listOf(
        FigmaDemoMenuOption("Comment", "C", Res.drawable.figma_comment),
        FigmaDemoMenuOption("Pin", "P", Res.drawable.figma_resources),
    ),
)

private fun figmaItem(
    resource: DrawableResource,
    description: String,
    hasMenu: Boolean = false,
) = FigmaBarItem(
    icon = BottomBarIcon(
        resource = resource,
        contentDescription = description,
    ),
    hasMenu = hasMenu,
)
