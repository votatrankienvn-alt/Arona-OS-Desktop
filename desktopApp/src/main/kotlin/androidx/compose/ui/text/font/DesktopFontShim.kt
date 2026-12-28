package androidx.compose.ui.text.font

import androidx.compose.ui.text.platform.Font
import com.kienpapai.aronaos.launcher.R

fun Font(resId: Int, weight: FontWeight = FontWeight.Normal, style: FontStyle = FontStyle.Normal): Font {
    val resourcePath = when (resId) {
        R.font.exo_2 -> "font/exo_2.ttf"
        R.font.plus_jakarta_sans -> "font/plus_jakarta_sans.ttf"
        R.font.jetbrains_mono -> "font/jetbrains_mono.ttf"
        else -> "font/exo_2.ttf"
    }
    return Font(resource = resourcePath, weight = weight, style = style)
}
