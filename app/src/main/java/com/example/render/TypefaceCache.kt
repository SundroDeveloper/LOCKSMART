package com.example.render

import android.content.Context
import android.graphics.Typeface
import androidx.compose.ui.text.font.FontFamily
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.model.ClockFontStyle
import com.example.ui.theme.BebasNeueFamily
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.PacificoFamily
import com.example.ui.theme.PlayfairDisplayFamily
import com.example.ui.theme.PlusJakartaSansFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.SyneFamily
import com.example.ui.theme.UnboundedFamily

object TypefaceCache {
  private val cache = mutableMapOf<ClockFontStyle, Typeface>()

  fun getTypeface(context: Context, style: ClockFontStyle): Typeface {
    cache[style]?.let { return it }
    val resId = when (style) {
      ClockFontStyle.SPACE_GROTESK -> R.font.space_grotesk
      ClockFontStyle.UNBOUNDED -> R.font.unbounded
      ClockFontStyle.BEBAS_NEUE -> R.font.bebas_neue
      ClockFontStyle.SYNE -> R.font.syne
      ClockFontStyle.PLAYFAIR -> R.font.playfair_display
      ClockFontStyle.JETBRAINS_MONO -> R.font.jetbrains_mono
      ClockFontStyle.PACIFICO -> R.font.pacifico
      ClockFontStyle.PLUS_JAKARTA -> R.font.plus_jakarta_sans
    }
    val tf = runCatching { ResourcesCompat.getFont(context, resId) }.getOrNull() ?: Typeface.DEFAULT_BOLD
    cache[style] = tf
    return tf
  }

  fun getUiMonoTypeface(context: Context): Typeface =
    getTypeface(context, ClockFontStyle.JETBRAINS_MONO)

  fun getComposeFontFamily(style: ClockFontStyle): FontFamily = when (style) {
    ClockFontStyle.SPACE_GROTESK -> SpaceGroteskFamily
    ClockFontStyle.UNBOUNDED -> UnboundedFamily
    ClockFontStyle.BEBAS_NEUE -> BebasNeueFamily
    ClockFontStyle.SYNE -> SyneFamily
    ClockFontStyle.PLAYFAIR -> PlayfairDisplayFamily
    ClockFontStyle.JETBRAINS_MONO -> JetBrainsMonoFamily
    ClockFontStyle.PACIFICO -> PacificoFamily
    ClockFontStyle.PLUS_JAKARTA -> PlusJakartaSansFamily
  }
}
