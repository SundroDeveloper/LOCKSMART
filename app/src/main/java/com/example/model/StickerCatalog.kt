package com.example.model

enum class StickerPack(val title: String) {
  Y2K_CHROME("Y2K & Cyber"),
  CELESTIAL("Celestial"),
  RETRO_STREET("Street & Retro"),
  FRAMES_HUD("HUD & Frames")
}

data class VectorStickerSpec(
  val id: String,
  val name: String,
  val pack: StickerPack,
  val defaultPrimary: Long,
  val defaultSecondary: Long
)

data class ColorPalettePreset(
  val id: String,
  val name: String,
  val primary: Long,
  val secondary: Long,
  val tertiary: Long,
  val background: Long
)

data class CustomStickerItem(
  val id: String,
  val name: String,
  val imagePath: String,
  val createdAt: Long
)

object StickerCatalog {
  val vectorStickers: List<VectorStickerSpec> = listOf(
    // Y2K & Cyber
    VectorStickerSpec("chrome_star", "Holo Star", StickerPack.Y2K_CHROME, 0xFF22D3EE, 0xFF8B6BFF),
    VectorStickerSpec("cyber_butterfly", "Cyber Moth", StickerPack.Y2K_CHROME, 0xFFFF5C8D, 0xFF22D3EE),
    VectorStickerSpec("acid_smiley", "Acid Smile", StickerPack.Y2K_CHROME, 0xFFD9F99D, 0xFF10B981),
    VectorStickerSpec("pixel_heart", "Pixel Heart", StickerPack.Y2K_CHROME, 0xFFFF477E, 0xFFFFC2D1),
    VectorStickerSpec("holo_sparkle", "4-Pt Sparkle", StickerPack.Y2K_CHROME, 0xFFFFFFFF, 0xFF22D3EE),
    VectorStickerSpec("lightning_bolt", "Volt Bolt", StickerPack.Y2K_CHROME, 0xFFFACC15, 0xFFFF6B35),
    VectorStickerSpec("chrome_prism", "Star Prism", StickerPack.Y2K_CHROME, 0xFFC084FC, 0xFF38BDF8),
    VectorStickerSpec("neon_crown", "Pixel Crown", StickerPack.Y2K_CHROME, 0xFFFBBF24, 0xFFF472B6),

    // Celestial
    VectorStickerSpec("crescent_moon", "Lunar Crescent", StickerPack.CELESTIAL, 0xFFFDE68A, 0xFF8B5CF6),
    VectorStickerSpec("saturn_planet", "Ringed Planet", StickerPack.CELESTIAL, 0xFF38BDF8, 0xFFF472B6),
    VectorStickerSpec("sunburst", "Sol Burst", StickerPack.CELESTIAL, 0xFFFB923C, 0xFFFDE047),
    VectorStickerSpec("cloud_puff", "Dream Cloud", StickerPack.CELESTIAL, 0xFFE0F2FE, 0xFFA5B4FC),
    VectorStickerSpec("botanical_leaf", "Monstera", StickerPack.CELESTIAL, 0xFF34D399, 0xFF059669),
    VectorStickerSpec("shooting_star", "Comet", StickerPack.CELESTIAL, 0xFF67E8F9, 0xFFF0ABFC),

    // Street & Retro
    VectorStickerSpec("cassette_tape", "Mix Tape", StickerPack.RETRO_STREET, 0xFFFF5C8D, 0xFF22D3EE),
    VectorStickerSpec("vinyl_disc", "Vinyl Disc", StickerPack.RETRO_STREET, 0xFF94A3B8, 0xFFEC4899),
    VectorStickerSpec("retro_gamepad", "Arcade Pad", StickerPack.RETRO_STREET, 0xFF8B6BFF, 0xFF34D399),
    VectorStickerSpec("polaroid_frame", "Mini Frame", StickerPack.RETRO_STREET, 0xFFF8FAFC, 0xFF38BDF8),
    VectorStickerSpec("caution_tape", "Hazard Strip", StickerPack.RETRO_STREET, 0xFFFACC15, 0xFF1E293B),
    VectorStickerSpec("barcode_tag", "Serial Tag", StickerPack.RETRO_STREET, 0xFFE2E8F0, 0xFF22D3EE),

    // HUD & Frames
    VectorStickerSpec("glass_card", "Glass Card", StickerPack.FRAMES_HUD, 0xFFFFFFFF, 0xFF22D3EE),
    VectorStickerSpec("concentric_target", "Radar Ring", StickerPack.FRAMES_HUD, 0xFF22D3EE, 0xFF8B6BFF),
    VectorStickerSpec("orbital_ring", "Orbital Arc", StickerPack.FRAMES_HUD, 0xFFC084FC, 0xFF34D399),
    VectorStickerSpec("aurora_ribbon", "Wave Ribbon", StickerPack.FRAMES_HUD, 0xFF38BDF8, 0xFFFF5C8D)
  )

  val palettes: List<ColorPalettePreset> = listOf(
    ColorPalettePreset("obsidian_violet", "Obsidian Violet", 0xFF8B6BFF, 0xFF22D3EE, 0xFFFF5C8D, 0xFF090B14),
    ColorPalettePreset("cyber_mint", "Cyber Mint", 0xFF10B981, 0xFF22D3EE, 0xFFA3E635, 0xFF061316),
    ColorPalettePreset("sunset_vapor", "Sunset Vapor", 0xFFFF5C8D, 0xFFFB923C, 0xFF8B5CF6, 0xFF14091B),
    ColorPalettePreset("sakura_dusk", "Sakura Dusk", 0xFFF472B6, 0xFFC084FC, 0xFFFDA4AF, 0xFF170D19),
    ColorPalettePreset("arctic_glass", "Arctic Glass", 0xFF38BDF8, 0xFFE0F2FE, 0xFF818CF8, 0xFF07111E),
    ColorPalettePreset("acid_lime", "Acid Lime", 0xFFBEF264, 0xFF2DD4BF, 0xFFFACC15, 0xFF0A1109),
    ColorPalettePreset("terracotta", "Warm Clay", 0xFFF97316, 0xFFFBBF24, 0xFFFB7185, 0xFF190E0A),
    ColorPalettePreset("monochrome", "Ink & Chrome", 0xFFE2E8F0, 0xFF94A3B8, 0xFFFFFFFF, 0xFF08090C)
  )

  val badgePresets: List<String> = listOf(
    "NIGHT STUDIO",
    "LOCKCRAFT // 26",
    "DO NOT DISTURB",
    "PURE VIBES",
    "FOCUS MODE",
    "CYBER DRIFT",
    "(★ ω ★)",
    "✧･ﾟ: *✧･ﾟ:*"
  )

  val swatchColors: List<Long> = listOf(
    0xFFFFFFFF,
    0xFFE2E8F0,
    0xFF94A3B8,
    0xFF0F172A,
    0xFF8B6BFF,
    0xFFA855F7,
    0xFF22D3EE,
    0xFF38BDF8,
    0xFF34D399,
    0xFFBEF264,
    0xFFFACC15,
    0xFFFB923C,
    0xFFFF5C8D,
    0xFFF43F5E
  )
}
