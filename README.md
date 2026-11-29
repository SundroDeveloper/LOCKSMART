# LockCraft Studio

A **Good Lock-inspired** lock screen clock, layered sticker, and procedural wallpaper setup studio for Android—built with **Kotlin** and **Jetpack Compose (Material 3)**.

---

## Features

### Lock Screen & Clock Depth Engine
- **Depth Mode Layering:** Place stickers **Behind Clock**, **In Front of Clock**, or **Depth Interleaved** with the clock digits using three compositing styles:
  - **Between Digits** — stickers weave cleanly between hours and minutes.
  - **Edge Interleave** — crisp clock digit rims overlap stickers for 3D depth.
  - **Prism Weave** — translucent clock ghosting lets underlying art shine through.
- **Clock-Attached Stickers:** Lock any sticker or badge to the clock widget so it moves and scales together with your clock.
- **6 Clock Layouts:** `Stacked`, `Inline`, `Editorial`, `Radial Dial`, `Split Duo`, and `Glass Pill`.
- **8 Bundled Fonts:** `Unbounded`, `Space Grotesk`, `Syne`, `Bebas Neue`, `Playfair Display`, `JetBrains Mono`, `Pacifico`, and `Plus Jakarta Sans`.
- **Clock Styling:** Solid, Gradient, Glassmorphic, Neon Outline, and Chrome fills, plus tilt, tracking, glow, shadow, 24-hour mode, date formats, and custom status pills.

### Procedural Wallpaper & Display Effects
- **9 Wallpaper Modes:** `Aurora Mesh`, `Neon Grid`, `Topographic`, `Orbital`, `Pixel Matrix`, `Starfield`, `Vapor Peaks`, `Liquid Chrome`, and **My Photo** (via the zero-permission Android Photo Picker).
- **Stackable Display FX:** Film grain, halftone print dots, CRT scanlines, ambient bloom, cinema vignette, frosted glass lock frame, chromatic edge rim, and **Always-On Display (AOD)** OLED preview mode.

### Sticker Lab & Export
- **24+ Built-in Vector Stickers** across 4 packs (`Y2K & Cyber`, `Celestial`, `Street & Retro`, `HUD & Frames`) with dual-tone tints, die-cut borders, glow, shadow, and flip/rotate/scale gestures.
- **Freehand & Symmetry Draw Pad:** Draw custom glow stickers using Single, Mirror-X, or 4-Way Radial symmetry.
- **Photo Cutout Stickers:** Crop any photo into `Circle`, `Squircle`, `Star`, `Heart`, `Hexagon`, or `Polaroid` stickers with customizable die-cut borders.
- **Apply & Export:** Render crisp `1080×2400` HD+ setups straight to your **Lock Screen**, **Home Screen**, or **Both**, save PNGs to **Pictures/LockCraft Studio**, or share via the system share sheet.

---

## Tech Stack

- **UI:** Jetpack Compose, Material 3, Edge-to-Edge, Adaptive Navigation (`NavigationBar` / `NavigationRail`)
- **Graphics & Rendering:** Unified `android.graphics.Canvas` composition engine for live 60fps preview and `1080×2400` export
- **Persistence:** Room (`lock_setups`, `custom_stickers`) + Moshi JSON serialization
- **Media & Privacy:** Zero-permission Android Photo Picker (`PickVisualMedia`), `MediaStore`, `FileProvider`, `WallpaperManager`

---

## Project Structure

```text
app/src/main/java/com/example/
├── MainActivity.kt
├── data/
│   ├── CustomStickerEntity.kt
│   ├── SetupEntity.kt
│   ├── StudioDao.kt
│   ├── StudioDatabase.kt
│   └── StudioRepository.kt
├── model/
│   ├── CuratedSetups.kt
│   ├── SetupModels.kt
│   └── StickerCatalog.kt
├── render/
│   ├── BitmapExporter.kt
│   ├── LockScreenRenderEngine.kt
│   ├── TypefaceCache.kt
│   ├── VectorStickerEngine.kt
│   └── WallpaperArtEngine.kt
└── ui/
    ├── LockCraftApp.kt
    ├── components/
    │   ├── LockScreenStage.kt
    │   ├── StudioDockPanels.kt
    │   └── StudioPickers.kt
    ├── screens/
    │   ├── GalleryScreen.kt
    │   ├── StickerLabScreen.kt
    │   └── StudioScreen.kt
    ├── theme/
    │   ├── Color.kt
    │   ├── Theme.kt
    │   └── Type.kt
    └── viewmodel/
        └── StudioViewModel.kt
```

---

## Building Locally

1. Open the project folder in **Android Studio** (or build from the command line).
2. Let Gradle sync dependencies.
3. Run the app on an Android 7.0+ (API 24+) device or emulator, or build a release App Bundle via **Build > Generate Signed App Bundle / APK** for Google Play.
