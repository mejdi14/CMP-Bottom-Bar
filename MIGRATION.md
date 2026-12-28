# Migrating from 0.4.3 to the unreleased 0.5 API

Upgrade the styles and Core together, then recompile your app and any modules that expose these types. The artifact names are unchanged. The new shared item interface, constructors, callbacks and composable signatures are breaking changes. The ABI baselines in this checkout track future changes to the development API.

## Move state out of item models

| 0.4.3 | 0.5 checkout |
| --- | --- |
| `BottomBarItem()` base class and mutable item indices | `BottomBarItem` interface and a state holder per bar |
| `iconDrawable`, `selectedIconDrawable` | `BottomBarIcon(resource = …, selectedResource = …)` |
| `iconTintColor`, `selectedIconTint`, `sizeDifferenceComparedToParent` | `tint`, `selectedTint`, `sizeReduction` |
| Item `contentDescription`, `itemShape` | `BottomBarIcon.contentDescription`, item `shape` |
| `disableClickIfAlreadySelected` | Invert the flag for `BottomBarInteraction(dispatchClickWhenSelected = …)` |
| `clickActionListener`, `hoverActionListener` | Typed `onClick` and `onHover` where supported |
| `onItemClickListener(item, index: Int)` | `onClick(item, index: Int?)` on TinyGlide and Aztopia listeners |

Use `BottomBarSelectionMode.SELECT` for routes, `TOGGLE` for reversible selections and `NONE` for commands. SELECT suppresses repeated activation by default. Keep destination keys stable across translation and reordering. Supply nonblank, unique keys among siblings. Without explicit keys, Basic and Aztopia track positions and TinyGlide derives a key from the icon and description.

## Basic

Replace `bottomBarItems`, `basicBarConfig`, `parentModifier` and `onIconClick` with `items`, `config`, `modifier` and `onItemClick`. Use named arguments for models. Move `basicBarPosition` to `position` and change enum constants such as `HORIZONTAL_BOTTOM` to `HorizontalBottom`. Replace `BottomBarAdditionalItems` with `BasicBarAdditionalItems(startItem = …, endItem = …)`.

The [Basic example](smokeTest/distribution/basic/src/commonMain/kotlin/smoke/Consumer.kt) maps clicks to route keys. A main item reports its current zero-based index. An auxiliary action reports null. The item callback runs before the bar callback, so navigate in just one of them.

`rememberBasicBarState()` starts at index zero. Pass `initialSelectedIndex = null` for no initial selection. An empty list suspends the selection. A nonempty list clears a missing, disabled or action-only destination. To clear it explicitly during loading, use `state.select(null)`.

## TinyGlide

Keep the three required bar arguments and update the typed listener. Child callbacks still receive a zero-based parent/child pair. `select(key)` selects and expands an enabled destination. `expand(key)` can also open an enabled action-only parent. Use `collapse()` to keep selection or `dismiss()` to clear both. Set `closeOnItemSelect = false` for repeatable commands.

[Hoist the state and dock edge](smokeTest/distribution/tinyGlide/src/commonMain/kotlin/smoke/Consumer.kt). Initial and restored keys wait for the first nonempty list and take priority over indices. Removing or disabling a loaded parent clears its selection and expansion.

## Aztopia

Provide `rememberAztopiaState()` to control selection and expansion. An initial empty list preserves restored requests. Once items have loaded, removing a destination clears its selection even if the remaining list is empty. Programmatic selection is silent.

[Handle the three quick actions](smokeTest/distribution/aztopia/src/commonMain/kotlin/smoke/Consumer.kt) separately from navigation. Indices 1, 2 and 3 follow the declared trio order, including when a narrow layout stacks the actions. To close after a command, call `state.collapse()` in the action listener. Hiding the bar or disabling the center control also closes the menu.

## Platform and restoration checks

The checkout targets `iosArm64` and `iosSimulatorArm64`. Remove `iosX64` from configurations that consume these libraries. Android requires API 24 or newer.

Use a host that restores Compose saveable state. Selection and dock position survive recreation, while active drags do not. Use [saveable visibility](smokeTest/distribution/core/src/commonMain/kotlin/smoke/Consumer.kt) when a hidden bar should stay hidden. Check Back navigation, delayed item loading, keyboard activation, screen reader labels and changes in layout direction before shipping.
