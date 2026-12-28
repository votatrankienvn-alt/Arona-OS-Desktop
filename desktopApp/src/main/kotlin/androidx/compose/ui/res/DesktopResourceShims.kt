package androidx.compose.ui.res

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.toComposeImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import com.kienpapai.aronaos.launcher.R
import org.jetbrains.skia.Image

@Composable
fun painterResource(id: Int): Painter {
    return remember(id) {
        val fileName = when (id) {
            R.drawable.img_shittim_bg_1797591893092 -> "drawable/img_shittim_bg_1797591893092.jpg"
            R.drawable.img_sensei_badge_1797591892930 -> "drawable/img_sensei_badge_1797591892930.jpg"
            R.drawable.img_miku_solo_lobby_1797686968318 -> "drawable/img_miku_solo_lobby_179759189318.jpg"
            R.drawable.img_arona_miku_lobby_1797595813476 -> "drawable/img_arona_miku_lobby_1797595813476.jpg"
            R.drawable.img_plana_lobby_1797607089635 -> "drawable/img_plana_lobby_1797607089635.jpg"
            R.drawable.img_arona_lobby_1797591891891 -> "drawable/img_arona_lobby_1797591891891.jpg"
            else -> null
        }
        val bytes = fileName?.let { R::class.java.classLoader.getResourceAsStream(it)?.readBytes() }
            ?: run {
                // Fallback match by numeric suffix in drawable/
                val suffix = when (id) {
                    R.drawable.img_miku_solo_lobby_1797686968318 -> "1797686968318"
                    else -> ""
                }
                if (suffix.isNotEmpty()) {
                    R::class.java.classLoader.getResourceAsStream("drawable/img_miku_solo_lobby_$suffix.jpg")?.readBytes()
                } else null
            }
        if (bytes != null) {
            runCatching { BitmapPainter(Image.makeFromEncoded(bytes).toComposeImageBitmap()) }
                .getOrElse { ColorPainter(Color(0xFF0E1A2B)) }
        } else {
            ColorPainter(Color(0xFF0E1A2B))
        }
    }
}

@Composable
fun stringResource(id: Int): String {
    return when (id) {
        R.string.cd_shittim_bg -> "Shittim Chest Background"
        R.string.cd_sensei_badge -> "Sensei Badge"
        R.string.schale_title -> "S.C.H.A.L.E // SHITTIM CHEST OS"
        R.string.cd_miku_solo_mascot -> "Hatsune Miku"
        R.string.cd_arona_miku_mascot -> "Arona & Hatsune Miku"
        R.string.cd_plana_mascot -> "Plana"
        R.string.cd_arona_mascot -> "Arona"
        else -> ""
    }
}
