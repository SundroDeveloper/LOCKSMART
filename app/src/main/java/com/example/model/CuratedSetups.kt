package com.example.model

object CuratedSetups {
  fun createStarterSetups(): List<LockScreenSetup> = listOf(
    LockScreenSetup(
      id = "preset_cyber_depth",
      name = "Cyber Depth 2026",
      isFavorite = true,
      updatedAt = 1795924000000L,
      wallpaperConfig = WallpaperConfig(
        artStyle = WallpaperArtStyle.AURORA_MESH,
        primaryColor = 0xFF8B6BFF,
        secondaryColor = 0xFF22D3EE,
        tertiaryColor = 0xFFFF5C8D,
        backgroundColor = 0xFF080A12,
        patternScale = 1.1f,
        patternSeed = 17,
        dimOverlay = 0.1f
      ),
      effectsConfig = EffectsConfig(
        grainIntensity = 0.2f,
        vignetteIntensity = 0.32f,
        ambientGlow = 0.55f,
        chromaticRim = true
      ),
      clockConfig = ClockConfig(
        layout = ClockLayout.STACKED,
        fontStyle = ClockFontStyle.UNBOUNDED,
        fillMode = ClockFillMode.GRADIENT,
        primaryColor = 0xFFFFFFFF,
        secondaryColor = 0xFF22D3EE,
        scale = 1.12f,
        offsetY = -0.13f,
        shadowIntensity = 0.55f,
        glowIntensity = 0.45f,
        statusBadgeText = "CYBER DEPTH // 26",
        showStatusBadge = true,
        depthModeEnabled = true,
        depthSplitStyle = DepthSplitStyle.BETWEEN_HOURS_MINUTES
      ),
      stickers = listOf(
        StickerLayer(
          id = "st_orb_back",
          label = "Orbital Arc",
          kind = StickerKind.VECTOR_ART,
          vectorId = "orbital_ring",
          layerPlacement = LayerPlacement.BEHIND_CLOCK,
          zOrder = 0,
          attachToClock = true,
          normX = 0.5f,
          normY = 0.34f,
          scale = 2.0f,
          rotation = -14f,
          opacity = 0.72f,
          tintColor = 0xFF8B6BFF,
          secondaryTintColor = 0xFF22D3EE,
          glowIntensity = 0.5f
        ),
        StickerLayer(
          id = "st_prism_depth",
          label = "Star Prism",
          kind = StickerKind.VECTOR_ART,
          vectorId = "chrome_prism",
          layerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
          zOrder = 1,
          attachToClock = true,
          normX = 0.64f,
          normY = 0.37f,
          scale = 1.15f,
          rotation = 12f,
          opacity = 0.96f,
          tintColor = 0xFF22D3EE,
          secondaryTintColor = 0xFFFF5C8D,
          outlineColor = 0xFFFFFFFF,
          outlineWidth = 2.5f,
          glowIntensity = 0.65f,
          depthOverlapAmount = 0.65f
        ),
        StickerLayer(
          id = "st_sparkle_front",
          label = "4-Pt Sparkle",
          kind = StickerKind.VECTOR_ART,
          vectorId = "holo_sparkle",
          layerPlacement = LayerPlacement.IN_FRONT_OF_CLOCK,
          zOrder = 2,
          attachToClock = true,
          normX = 0.25f,
          normY = 0.22f,
          scale = 0.65f,
          rotation = -8f,
          tintColor = 0xFFFFFFFF,
          secondaryTintColor = 0xFF22D3EE,
          glowIntensity = 0.8f
        ),
        StickerLayer(
          id = "st_barcode_bottom",
          label = "Serial Tag",
          kind = StickerKind.VECTOR_ART,
          vectorId = "barcode_tag",
          layerPlacement = LayerPlacement.IN_FRONT_OF_CLOCK,
          zOrder = 3,
          attachToClock = false,
          normX = 0.5f,
          normY = 0.79f,
          scale = 0.95f,
          opacity = 0.8f,
          tintColor = 0xFFE2E8F0,
          secondaryTintColor = 0xFF22D3EE
        )
      )
    ),
    LockScreenSetup(
      id = "preset_liquid_chrome",
      name = "Liquid Holo Glass",
      isFavorite = true,
      updatedAt = 1795923000000L,
      wallpaperConfig = WallpaperConfig(
        artStyle = WallpaperArtStyle.LIQUID_CHROME,
        primaryColor = 0xFFC084FC,
        secondaryColor = 0xFF38BDF8,
        tertiaryColor = 0xFF2DD4BF,
        backgroundColor = 0xFF07080F,
        dimOverlay = 0.16f
      ),
      effectsConfig = EffectsConfig(
        grainIntensity = 0.15f,
        vignetteIntensity = 0.28f,
        glassFrameEnabled = true,
        ambientGlow = 0.4f
      ),
      clockConfig = ClockConfig(
        layout = ClockLayout.EDITORIAL,
        fontStyle = ClockFontStyle.PLAYFAIR,
        fillMode = ClockFillMode.GLASS,
        primaryColor = 0xFFFFFFFF,
        secondaryColor = 0xFF38BDF8,
        scale = 1.05f,
        offsetY = -0.15f,
        statusBadgeText = "HOLOGRAPHIC",
        depthModeEnabled = true,
        depthSplitStyle = DepthSplitStyle.PARTIAL_EDGE_CUTOUT
      ),
      stickers = listOf(
        StickerLayer(
          id = "st_moth_depth",
          label = "Cyber Moth",
          kind = StickerKind.VECTOR_ART,
          vectorId = "cyber_butterfly",
          layerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
          zOrder = 0,
          attachToClock = true,
          normX = 0.73f,
          normY = 0.27f,
          scale = 0.95f,
          rotation = 18f,
          tintColor = 0xFF38BDF8,
          secondaryTintColor = 0xFFC084FC,
          outlineColor = 0xFFFFFFFF,
          outlineWidth = 2f,
          glowIntensity = 0.6f
        ),
        StickerLayer(
          id = "st_moon_back",
          label = "Lunar Crescent",
          kind = StickerKind.VECTOR_ART,
          vectorId = "crescent_moon",
          layerPlacement = LayerPlacement.BEHIND_CLOCK,
          zOrder = 1,
          attachToClock = true,
          normX = 0.27f,
          normY = 0.24f,
          scale = 1.1f,
          rotation = -20f,
          tintColor = 0xFFE0F2FE,
          secondaryTintColor = 0xFF818CF8,
          glowIntensity = 0.55f
        )
      )
    ),
    LockScreenSetup(
      id = "preset_vapor_peaks",
      name = "Vapor Horizon",
      isFavorite = false,
      updatedAt = 1795922000000L,
      wallpaperConfig = WallpaperConfig(
        artStyle = WallpaperArtStyle.VAPOR_ART,
        primaryColor = 0xFFFF5C8D,
        secondaryColor = 0xFF22D3EE,
        tertiaryColor = 0xFFFB923C,
        backgroundColor = 0xFF14091B,
        dimOverlay = 0.14f
      ),
      effectsConfig = EffectsConfig(
        grainIntensity = 0.18f,
        scanlineIntensity = 0.28f,
        vignetteIntensity = 0.4f,
        chromaticRim = true
      ),
      clockConfig = ClockConfig(
        layout = ClockLayout.SPLIT_DUOTONE,
        fontStyle = ClockFontStyle.BEBAS_NEUE,
        fillMode = ClockFillMode.NEON_OUTLINE,
        primaryColor = 0xFF22D3EE,
        secondaryColor = 0xFFFF5C8D,
        scale = 1.18f,
        offsetY = -0.18f,
        glowIntensity = 0.7f,
        strokeWidth = 3.0f,
        statusBadgeText = "SYNTH // 1989",
        depthModeEnabled = true,
        depthSplitStyle = DepthSplitStyle.BETWEEN_HOURS_MINUTES
      ),
      stickers = listOf(
        StickerLayer(
          id = "st_cassette",
          label = "Mix Tape",
          kind = StickerKind.VECTOR_ART,
          vectorId = "cassette_tape",
          layerPlacement = LayerPlacement.IN_FRONT_OF_CLOCK,
          zOrder = 0,
          attachToClock = false,
          normX = 0.24f,
          normY = 0.72f,
          scale = 0.85f,
          rotation = -12f,
          tintColor = 0xFFFF5C8D,
          secondaryTintColor = 0xFF22D3EE,
          outlineColor = 0xFFFFFFFF,
          outlineWidth = 2f
        ),
        StickerLayer(
          id = "st_radar",
          label = "Radar Ring",
          kind = StickerKind.VECTOR_ART,
          vectorId = "concentric_target",
          layerPlacement = LayerPlacement.BEHIND_CLOCK,
          zOrder = 1,
          attachToClock = true,
          normX = 0.5f,
          normY = 0.29f,
          scale = 1.75f,
          opacity = 0.45f,
          tintColor = 0xFF22D3EE,
          secondaryTintColor = 0xFFFF5C8D
        )
      )
    ),
    LockScreenSetup(
      id = "preset_bauhaus_swiss",
      name = "Bauhaus Orbital",
      isFavorite = false,
      updatedAt = 1795921000000L,
      wallpaperConfig = WallpaperConfig(
        artStyle = WallpaperArtStyle.ORBITAL,
        primaryColor = 0xFFF97316,
        secondaryColor = 0xFF34D399,
        tertiaryColor = 0xFFFACC15,
        backgroundColor = 0xFF101218,
        patternScale = 1.05f,
        patternSeed = 9,
        dimOverlay = 0.05f
      ),
      effectsConfig = EffectsConfig(
        grainIntensity = 0.35f,
        halftoneIntensity = 0.22f,
        vignetteIntensity = 0.25f
      ),
      clockConfig = ClockConfig(
        layout = ClockLayout.RADIAL_DIAL,
        fontStyle = ClockFontStyle.JETBRAINS_MONO,
        fillMode = ClockFillMode.SOLID,
        primaryColor = 0xFFF8FAFC,
        secondaryColor = 0xFFF97316,
        scale = 1.05f,
        offsetY = -0.11f,
        dateFormat = DateDisplayFormat.NUMERIC_DOTS,
        statusBadgeText = "SWISS GRID 04",
        depthModeEnabled = true,
        depthSplitStyle = DepthSplitStyle.TRANSLUCENT_WEAVE
      ),
      stickers = listOf(
        StickerLayer(
          id = "st_planet",
          label = "Ringed Planet",
          kind = StickerKind.VECTOR_ART,
          vectorId = "saturn_planet",
          layerPlacement = LayerPlacement.DEPTH_INTERLEAVED,
          zOrder = 0,
          attachToClock = true,
          normX = 0.3f,
          normY = 0.42f,
          scale = 0.9f,
          rotation = -16f,
          tintColor = 0xFFF97316,
          secondaryTintColor = 0xFFFACC15,
          outlineColor = 0xFFFFFFFF,
          outlineWidth = 2f
        ),
        StickerLayer(
          id = "st_badge_pill",
          label = "Custom Pill",
          kind = StickerKind.TEXT_BADGE,
          textContent = "PURE VIBES",
          layerPlacement = LayerPlacement.IN_FRONT_OF_CLOCK,
          zOrder = 1,
          attachToClock = false,
          normX = 0.72f,
          normY = 0.68f,
          scale = 0.9f,
          rotation = 6f,
          tintColor = 0xFF34D399,
          secondaryTintColor = 0xFF0F172A,
          outlineColor = 0xFFFFFFFF,
          outlineWidth = 2f
        )
      )
    )
  )
}
