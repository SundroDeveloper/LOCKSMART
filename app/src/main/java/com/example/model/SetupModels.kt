package com.example.model

import com.squareup.moshi.JsonClass

enum class WallpaperArtStyle(val displayName: String, val subtitle: String) {
  AURORA_MESH("Aurora Mesh", "Fluid multi-node glow"),
  NEON_GRID("Neon Grid", "Synth horizon & wireframe"),
  TOPOGRAPHIC("Topographic", "Flowing contour ridges"),
  ORBITAL("Orbital", "Swiss Bauhaus rings"),
  CYBER_MATRIX("Pixel Matrix", "Dithered cyber dots"),
  STARFIELD("Starfield", "Deep nebula & stars"),
  VAPOR_ART("Vapor Peaks", "Cyber mountain artwork"),
  LIQUID_CHROME("Liquid Chrome", "Holographic glass waves"),
  CUSTOM_PHOTO("My Photo", "Pick from gallery")
}

enum class ClockLayout(val displayName: String) {
  STACKED("Stacked"),
  INLINE("Inline"),
  EDITORIAL("Editorial"),
  RADIAL_DIAL("Radial Dial"),
  SPLIT_DUOTONE("Split Duo"),
  MINIMAL_PILL("Glass Pill")
}

enum class ClockFontStyle(val displayName: String) {
  SPACE_GROTESK("Grotesk"),
  UNBOUNDED("Unbounded"),
  BEBAS_NEUE("Condensed"),
  SYNE("Avant Syne"),
  PLAYFAIR("Editorial"),
  JETBRAINS_MONO("Tech Mono"),
  PACIFICO("Script"),
  PLUS_JAKARTA("Clean Sans")
}

enum class ClockFillMode(val displayName: String) {
  SOLID("Solid"),
  GRADIENT("Gradient"),
  GLASS("Glass"),
  NEON_OUTLINE("Neon Edge"),
  CHROME("Chrome")
}

enum class DateDisplayFormat(val displayName: String) {
  DAY_MONTH_DATE("SAT, NOV 28"),
  NUMERIC_DOTS("28.11.2026"),
  FULL_DAY("Saturday · Nov 28"),
  MINIMAL_HIDDEN("Hidden")
}

enum class DepthSplitStyle(val displayName: String, val description: String) {
  BETWEEN_HOURS_MINUTES("Between Digits", "Stickers weave between top hours and bottom minutes"),
  PARTIAL_EDGE_CUTOUT("Edge Interleave", "Clock front rim overlaps stickers for 3D depth"),
  TRANSLUCENT_WEAVE("Prism Weave", "Translucent clock ghosting lets stickers shine through")
}

enum class LayerPlacement(val displayName: String, val shortLabel: String) {
  BEHIND_CLOCK("Behind Clock", "Back"),
  DEPTH_INTERLEAVED("Depth Mode (Clock Interleaved)", "Depth"),
  IN_FRONT_OF_CLOCK("In Front of Clock", "Front")
}

enum class StickerKind {
  VECTOR_ART,
  CUSTOM_IMAGE,
  TEXT_BADGE
}

enum class CutoutShape(val displayName: String) {
  CIRCLE("Circle"),
  SQUIRCLE("Squircle"),
  STAR("Star"),
  HEART("Heart"),
  HEXAGON("Hexagon"),
  POLAROID("Polaroid")
}

@JsonClass(generateAdapter = true)
data class WallpaperConfig(
  val artStyle: WallpaperArtStyle = WallpaperArtStyle.AURORA_MESH,
  val customPhotoUri: String? = null,
  val primaryColor: Long = 0xFF8B6BFF,
  val secondaryColor: Long = 0xFF22D3EE,
  val tertiaryColor: Long = 0xFFFF5C8D,
  val backgroundColor: Long = 0xFF090B14,
  val patternScale: Float = 1.0f,
  val patternSeed: Int = 42,
  val blurAmount: Float = 0.0f,
  val dimOverlay: Float = 0.12f,
  val accentAngle: Float = 35f
)

@JsonClass(generateAdapter = true)
data class EffectsConfig(
  val grainIntensity: Float = 0.22f,
  val halftoneIntensity: Float = 0.0f,
  val scanlineIntensity: Float = 0.0f,
  val vignetteIntensity: Float = 0.35f,
  val ambientGlow: Float = 0.45f,
  val glassFrameEnabled: Boolean = false,
  val chromaticRim: Boolean = false,
  val aodPreviewMode: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ClockConfig(
  val layout: ClockLayout = ClockLayout.STACKED,
  val fontStyle: ClockFontStyle = ClockFontStyle.UNBOUNDED,
  val fillMode: ClockFillMode = ClockFillMode.GRADIENT,
  val primaryColor: Long = 0xFFFFFFFF,
  val secondaryColor: Long = 0xFF22D3EE,
  val scale: Float = 1.0f,
  val letterSpacing: Float = 0.0f,
  val offsetX: Float = 0.0f,
  val offsetY: Float = -0.14f,
  val rotation: Float = 0.0f,
  val shadowIntensity: Float = 0.45f,
  val glowIntensity: Float = 0.3f,
  val strokeWidth: Float = 2.5f,
  val use24Hour: Boolean = false,
  val showSeconds: Boolean = false,
  val dateFormat: DateDisplayFormat = DateDisplayFormat.DAY_MONTH_DATE,
  val statusBadgeText: String = "NIGHT STUDIO",
  val showStatusBadge: Boolean = true,
  val depthModeEnabled: Boolean = true,
  val depthSplitStyle: DepthSplitStyle = DepthSplitStyle.BETWEEN_HOURS_MINUTES
)

@JsonClass(generateAdapter = true)
data class StickerLayer(
  val id: String,
  val label: String,
  val kind: StickerKind,
  val vectorId: String? = null,
  val imagePath: String? = null,
  val textContent: String? = null,
  val layerPlacement: LayerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
  val zOrder: Int = 0,
  val attachToClock: Boolean = false,
  val normX: Float = 0.5f,
  val normY: Float = 0.38f,
  val scale: Float = 1.0f,
  val rotation: Float = 0.0f,
  val opacity: Float = 1.0f,
  val tintColor: Long = 0xFF22D3EE,
  val secondaryTintColor: Long = 0xFF8B6BFF,
  val useOriginalColors: Boolean = false,
  val outlineColor: Long = 0xFFFFFFFF,
  val outlineWidth: Float = 0.0f,
  val glowIntensity: Float = 0.35f,
  val shadowIntensity: Float = 0.35f,
  val flipHorizontal: Boolean = false,
  val isLocked: Boolean = false,
  val isVisible: Boolean = true,
  val depthOverlapAmount: Float = 0.55f
)

@JsonClass(generateAdapter = true)
data class LockScreenSetup(
  val id: String,
  val name: String,
  val isFavorite: Boolean = false,
  val updatedAt: Long = System.currentTimeMillis(),
  val wallpaperConfig: WallpaperConfig = WallpaperConfig(),
  val effectsConfig: EffectsConfig = EffectsConfig(),
  val clockConfig: ClockConfig = ClockConfig(),
  val stickers: List<StickerLayer> = emptyList()
)
