package com.khayalsharifli.erisimdenetleyici.ui.tema

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Karar renkleri — KABUL / BEKLEMEDE / IHLAL */
object KararRenkleri {
    val kabul = Color(0xFF1B8A4C)
    val beklemede = Color(0xFFB7791F)
    val ihlal = Color(0xFFC62828)
}

private val AcikRenkler = lightColorScheme(
    primary = Color(0xFF1F4E79),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9E6F5),
    onPrimaryContainer = Color(0xFF0B2545),
    secondary = Color(0xFF3C6E71),
    secondaryContainer = Color(0xFFD5EAEA),
    surface = Color.White,
    surfaceVariant = Color(0xFFEEF1F6),
    surfaceContainer = Color.White,
    background = Color(0xFFF1F4F9),
    outlineVariant = Color(0xFFD5DBE5),
    error = KararRenkleri.ihlal
)

private val KoyuRenkler = darkColorScheme(
    primary = Color(0xFF9CC4F0),
    onPrimary = Color(0xFF0B2545),
    primaryContainer = Color(0xFF274B73),
    onPrimaryContainer = Color(0xFFD9E6F5),
    secondary = Color(0xFF9FD3D5),
    secondaryContainer = Color(0xFF2E5456),
    surface = Color(0xFF14181F),
    surfaceVariant = Color(0xFF232A35),
    background = Color(0xFF0F1318),
    error = Color(0xFFFF8A80)
)

@Composable
fun ErisimDenetleyiciTema(
    koyu: Boolean = isSystemInDarkTheme(),
    icerik: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (koyu) KoyuRenkler else AcikRenkler,
        content = icerik
    )
}
