# Third-party notice — Kyant Backdrop (vendored)

The Kotlin sources in this directory (`com.kyant.backdrop`) are vendored from
**Kyant0/AndroidLiquidGlass** ("Backdrop" — Compose Liquid Glass effects),
Copyright 2025 Kyant, licensed under the **Apache License, Version 2.0**.
Full license text: `LICENSE.txt` in this directory.
Upstream: https://github.com/Kyant0/AndroidLiquidGlass

## Local modifications (for the single-target Android app)

- KMP `expect`/`actual` declarations merged into their Android
  implementations (`Platform.kt`, `RuntimeShader.kt`,
  `internal/RenderEffect.kt`).
- Dropped unused parts: the `drawBackdrop()` facade with its
  Shadow/InnerShadow modifiers, `CanvasBackdrop`, `CombinedBackdrop`, and
  `EmptyBackdrop`. The Highlight modifier (specular SDF rim) and its internal
  `Paint`/`Outline` helpers are vendored too — DPI Mobile applies
  `Highlight.Default` directly instead of through the facade, keeping its own
  gradient border/shadow styling underneath.
- `Lens.kt`: removed the optional `io.github.kyant0:shapes`
  `RoundedRectangularShape` branch (androidx `CornerBasedShape` covers the
  app's shapes).
- `internal/LayerRecorder.kt`: replaced the upstream context receiver
  (needs a newer Kotlin than this project's 2.1.0) with the density from
  the `DrawScope` receiver — equivalent at the call sites.
- Stripped `org.intellij.lang.annotations.Language` annotations.
- Compose 1.7 API adaptations (`toColorLong` → `toArgb`, dropped
  `GraphicsLayerScope.blendMode/colorFilter`) and a `NewApi` lint guard on
  `RuntimeShaderCache` (callers already gate on API 33+).
- Crash fix (launch crash `IllegalStateException: Size is unspecified`):
  `DrawBackdropNode.updateEffects()` and `effects/Lens.kt` now bail out
  while `size` is still `Size.Unspecified` (effects can run pre-layout from
  `onAttach`); `draw()` re-applies them once a real size is known.

The published Maven artifact (`io.github.kyant0:backdrop-android`) is built
with Kotlin 2.5 / Compose 1.13, which this project's Kotlin 2.1.0 /
Compose BOM 2025.02 toolchain cannot consume, hence vendoring.
