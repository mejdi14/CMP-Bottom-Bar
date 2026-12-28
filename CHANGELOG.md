# Changelog

## Unreleased · 0.5.0-SNAPSHOT

This release line changes the public API. See the [migration guide](MIGRATION.md) before upgrading from 0.4.3.

- **Core** adds saveable visibility, shared docking and input handling during exit. Item configuration is separate from selection and uses typed listeners.
- **Basic** adds keyed selection, saveable docking, accessible dot and text badges, and scrolling to selected or focused items. Hiding the bar cancels pending presses and docking.
- **TinyGlide** restores selection, expansion and dock position. Keyboard movement skips disabled items, child actions stay tied to the active menu, and oversized menus scroll on both axes.
- **Aztopia** adds saveable keyed selection, hoisted quick actions, localized labels and reduced motion. Navigation lanes scroll independently and the radial layout adapts to narrow screens.
- **Distribution** tracks Kotlin ABI for all four libraries. The styles use Compose Material internally. The release checks cover 24 root and target publications in a fresh local repository. Central staging and release remain manual.

## 0.4.3

Published on Maven Central for Core, Basic, TinyGlide and Aztopia. See the [published quick start](README.md#quick-start-for-043) and [tagged source](https://github.com/mejdi14/CMP-Bottom-Bar/tree/v0.4.3).
