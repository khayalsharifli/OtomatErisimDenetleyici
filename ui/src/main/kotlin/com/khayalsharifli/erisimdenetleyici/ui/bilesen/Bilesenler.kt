package com.khayalsharifli.erisimdenetleyici.ui.bilesen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/** Kararın rengi */
fun Karar.renk(): Color = when (this) {
    Karar.KABUL -> KararRenkleri.kabul
    Karar.BEKLEMEDE -> KararRenkleri.beklemede
    Karar.IHLAL -> KararRenkleri.ihlal
}

/** Kararın Türkçe adı */
fun Karar.turkce(): String = when (this) {
    Karar.KABUL -> "KABUL"
    Karar.BEKLEMEDE -> "BEKLEMEDE"
    Karar.IHLAL -> "İHLAL"
}

@Composable
fun KararRozeti(karar: Karar, modifier: Modifier = Modifier, buyuk: Boolean = false) {
    Text(
        text = "${karar.turkce()}  ·  ${karar.etiket}",
        color = Color.White,
        fontWeight = FontWeight.Bold,
        style = if (buyuk) MaterialTheme.typography.titleMedium else MaterialTheme.typography.labelMedium,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(karar.renk())
            .padding(horizontal = if (buyuk) 16.dp else 10.dp, vertical = if (buyuk) 8.dp else 4.dp)
    )
}

@Composable
fun BolumBasligi(metin: String, modifier: Modifier = Modifier) {
    Text(
        text = metin,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.padding(top = 8.dp, bottom = 4.dp)
    )
}

@Composable
fun BilgiKarti(modifier: Modifier = Modifier, icerik: @Composable () -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) { icerik() }
    }
}

/** Tek satırlık anahtar–değer gösterimi */
@Composable
fun AnahtarDeger(anahtar: String, deger: String, tekTip: Boolean = false) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(anahtar, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            deger,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            fontFamily = if (tekTip) FontFamily.Monospace else FontFamily.Default
        )
    }
}

/** Basit tablo: başlık satırı + satırlar; hücre genişlikleri ağırlıkla verilir. */
@Composable
fun BasitTablo(basliklar: List<String>, satirlar: List<List<String>>, agirliklar: List<Float>) {
    Column(Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(6.dp)) {
            basliklar.forEachIndexed { i, b ->
                Text(b, Modifier.weight(agirliklar[i]), style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            }
        }
        satirlar.forEachIndexed { r, satir ->
            Row(
                Modifier.fillMaxWidth()
                    .background(if (r % 2 == 0) Color.Transparent else MaterialTheme.colorScheme.surfaceVariant)
                    .padding(6.dp)
            ) {
                satir.forEachIndexed { i, h ->
                    Text(h, Modifier.weight(agirliklar[i]), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
            }
        }
    }
}
