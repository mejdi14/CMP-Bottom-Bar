# CMP Bottom Bar

Build a navigation bar in Compose Multiplatform. Choose **Basic** for destinations along an edge, **TinyGlide** for nested commands, or **Aztopia** for navigation around a central quick-action menu.

**Maven Central ships 0.4.3.** This checkout is **0.5.0-SNAPSHOT** and changes the public API. Start with the published example below or follow the [migration guide](MIGRATION.md) for the checkout.

## Install 0.4.3

In a Compose Multiplatform project with `mavenCentral()`, add the style you want to the shared module. Basic uses your app’s Compose drawable resources.

```kotlin
kotlin {
    sourceSets.commonMain.dependencies {
        implementation("io.github.mejdi14:cmp-bottombar-basic:0.4.3")
        implementation(compose.components.resources)
    }
}
```

| Artifact in `io.github.mejdi14` | Choose it for |
| --- | --- |
| `cmp-bottombar-basic` | Horizontal or vertical icon navigation |
| `cmp-bottombar-tinyGlide` | Expandable parents and child commands |
| `cmp-bottombar-aztopia` | A center button with three radial actions |
| `cmp-bottombar-core` | Shared models and listeners for your own controls |

## Quick start for 0.4.3

Place this composable in the bottom slot of your screen. Pass two generated drawable resources from your app and connect `navigate` to your router. The bar tracks its own selection in this version.

```kotlin
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import basic.mejdi14.component.bottombar.BasicBottomBar
import basic.mejdi14.component.data.BasicBarConfig
import basic.mejdi14.component.data.BasicItem
import org.jetbrains.compose.resources.DrawableResource
import org.mejdi14.core.bottombar.data.BottomBarIcon

@Composable
fun AppBar(home: DrawableResource, inbox: DrawableResource, navigate: (String) -> Unit) {
    val homeItem = BasicItem(
        icon = BottomBarIcon(home, iconTintColor = Color.White),
        contentDescription = "Home",
        hoverText = "Home",
    )
    val inboxItem = BasicItem(
        icon = BottomBarIcon(inbox, iconTintColor = Color.White),
        contentDescription = "Inbox",
        hoverText = "Inbox",
    )
    BasicBottomBar(
        bottomBarItems = listOf(homeItem, inboxItem),
        basicBarConfig = BasicBarConfig(),
        parentModifier = Modifier,
        onIconClick = { item -> navigate(if (item === homeItem) "home" else "inbox") },
    )
}
```

## Try the unreleased 0.5 API

Use the modules in this checkout, for example `implementation(project(":basicBottomBar"))` in `commonMain.dependencies`. The three styles expose Core transitively. The demo and libraries target Android API 24+, desktop JVM, Wasm JS in the browser, iOS ARM64 devices and Apple Silicon simulators.

### Keep selection in sync with navigation

Give each destination a stable, unique key independent of its label and position. Pass the current route from your back stack to a single state holder per bar. This excerpt from the [complete Basic consumer](smokeTest/distribution/basic/src/commonMain/kotlin/smoke/Consumer.kt) handles deep links and Back as well as clicks.

```kotlin
val state = rememberBasicBarState(initialSelectedKey = route)
LaunchedEffect(route) { state.selectKey(route) }
BasicBottomBar(
    items = listOf(
        BasicItem(icon = home.copy(contentDescription = "Home"), key = "home"),
        BasicItem(
            icon = inbox.copy(contentDescription = "Inbox"),
            key = "inbox",
            badge = BasicBarBadge(contentDescription = "3 unread messages", text = "3"),
        ),
    ),
    state = state,
    onItemClick = { item, _ -> item.key?.let(navigate) },
)
```

Here `home` and `inbox` are `BottomBarIcon` values. Basic selection changes made through state are silent. Call `state.select(null)` to clear the indicator. Use `rememberSaveableBottomBarVisibilityState()` for visibility that survives host restoration, then call `hide()`, `show()` or `toggle()`.

### Customize each style

- [Basic](composeApp/src/commonMain/kotlin/org/mejdi14/project/demo/BasicDemo.kt) supports edge placement, indicators, tooltips and optional drag-to-dock through `BasicBarConfig`. Give the dock the full area it can move in. Auxiliary actions report a null index.
- [TinyGlide](composeApp/src/commonMain/kotlin/org/mejdi14/project/demo/TinyGlideDemo.kt) uses keys unique among siblings. Use `rememberTinyGlideState()` to select, expand, collapse or scroll to a parent. Set `TinyGlideChildrenLayout(itemsPerLine = 3)` to wrap commands.
- [Aztopia](composeApp/src/commonMain/kotlin/org/mejdi14/project/demo/AztopiaDemo.kt) exposes `rememberAztopiaState()` and `AztopiaBarStyle`. Navigation indices start at zero. Quick actions report 1 through 3 and stay open until you call `collapse()` or hide the bar.

Localize each icon’s `contentDescription`. Give a Basic badge its own spoken status and omit `text` for a dot. Keep labels meaningful without hover, provide room for keyboard focus, and use `AztopiaActionLabels` for menu labels and `reducedMotion = true` to skip Aztopia animations. All styles accept `BottomBarVisibilityAnimation.NONE` through their visibility configuration.

## Build and explore

The checkout uses Kotlin 2.4.10, Compose Multiplatform 1.11.1 and Android SDK 36. With JDK 21, run `./gradlew :composeApp:compileKotlinDesktop` to compile the demo. The [examples](composeApp/src/commonMain/kotlin/org/mejdi14/project/demo) also include seven checkout-only styles — Expandable, Gooey, Figma, Gallery, Reveal, Glass and Magnifying.

See the [changelog](CHANGELOG.md), [isolated consumer examples](smokeTest/distribution) and [maintainer release guide](RELEASING.md). Releases are staged manually.

## Credits and license

The `figmaBottomBar` style is independently implemented and inspired by the toolbar interface of [Figma](https://www.figma.com/). Figma is a trademark of Figma, Inc. This project is not affiliated with or endorsed by Figma.

The Gallery Spotlight demo uses the [Lorelei avatar style](https://www.dicebear.com/styles/lorelei/) by Lisa Wischofsky through DiceBear. Lorelei is licensed under [CC0 1.0](https://creativecommons.org/publicdomain/zero/1.0/).

Licensed under the [Apache License 2.0](LICENSE).
