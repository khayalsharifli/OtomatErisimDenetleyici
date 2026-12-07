package com.khayalsharifli.erisimdenetleyici.ui.bilesen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

/** Küçük, tek satırlık karar rozeti (yalnızca Türkçe ad; asla satır kırmaz). */
@Composable
fun KararRozeti(karar: Karar, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(999.dp))
            .background(karar.renk().copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(karar.renk()))
        Spacer(Modifier.width(6.dp))
        Text(
            karar.turkce(),
            color = karar.renk(),
            fontWeight = FontWeight.Bold,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            softWrap = false
        )
    }
}

/**
 * Büyük karar kartı: renkli zemin, Türkçe karar + İngilizce etiket, sağda kısa bir özet.
 * [ek] kartın altına (ör. ihlal ayrıntısı) eklenir.
 */
@Composable
fun KararKarti(
    karar: Karar,
    baslik: String,
    sagMetin: String,
    modifier: Modifier = Modifier,
    ek: @Composable ColumnScope.() -> Unit = {}
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = karar.renk())
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(baslik, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelMedium)
                    Text(
                        karar.turkce(), color = Color.White, fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.headlineSmall, maxLines = 1, softWrap = false
                    )
                    Text(karar.etiket, color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                }
                Text(
                    sagMetin, color = Color.White, style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold, textAlign = TextAlign.End
                )
            }
            ek()
        }
    }
}

/** Renkli kart içinde beyaz zeminli bilgi kutusu. */
@Composable
fun KartIciKutu(icerik: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(Color.White.copy(alpha = 0.16f)).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = icerik
    )
}

@Composable
fun BolumBasligi(metin: String, modifier: Modifier = Modifier, alt: String? = null) {
    Column(modifier.padding(top = 10.dp, bottom = 2.dp)) {
        Text(
            text = metin,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary
        )
        alt?.let {
            Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun BilgiKarti(modifier: Modifier = Modifier, dolgu: Boolean = true, icerik: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            if (dolgu) Modifier.padding(14.dp) else Modifier,
            verticalArrangement = Arrangement.spacedBy(if (dolgu) 8.dp else 0.dp),
            content = icerik
        )
    }
}

/** Politika kodu rozeti (P1 … P5), karara göre renklenir. */
@Composable
fun KodRozeti(kod: String, renk: Color = MaterialTheme.colorScheme.primary) {
    Box(
        Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(renk.copy(alpha = 0.14f)),
        contentAlignment = Alignment.Center
    ) {
        Text(kod, color = renk, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
    }
}

/** Tek satırlık anahtar–değer gösterimi; uzun değerler sağa hizalı olarak alt satıra kayar. */
@Composable
fun AnahtarDeger(anahtar: String, deger: String, tekTip: Boolean = false, degerRengi: Color = Color.Unspecified) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            anahtar, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.width(12.dp))
        Text(
            deger,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.SemiBold,
            textAlign = TextAlign.End,
            color = degerRengi,
            fontFamily = if (tekTip) FontFamily.Monospace else FontFamily.Default
        )
    }
}

/** Kart içinde kullanılan tablo: başlık satırı + satırlar; hücre genişlikleri ağırlıkla verilir. */
@Composable
fun BasitTablo(
    basliklar: List<String>,
    satirlar: List<List<String>>,
    agirliklar: List<Float>,
    hucreRengi: (satir: Int, sutun: Int) -> Color = { _, _ -> Color.Unspecified }
) {
    BilgiKarti(dolgu = false) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            basliklar.forEachIndexed { i, b ->
                Text(
                    b, Modifier.weight(agirliklar[i]), style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
        satirlar.forEachIndexed { r, satir ->
            if (r > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            Row(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp)) {
                satir.forEachIndexed { i, h ->
                    Text(
                        h, Modifier.weight(agirliklar[i]), style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace, color = hucreRengi(r, i),
                        fontWeight = if (i == 0) FontWeight.SemiBold else FontWeight.Normal
                    )
                }
            }
        }
    }
}
