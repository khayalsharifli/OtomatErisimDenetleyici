package com.khayalsharifli.erisimdenetleyici.ui.izanaliz

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.presentation.izanaliz.IzAnalizViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KararKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KartIciKutu
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.renk
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.turkce
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/** Çevrimdışı iz analizi: bir olay günlüğü yapıştırılır, her adım için otomat durumları listelenir. */
@Composable
fun IzAnalizEkrani(viewModel: IzAnalizViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        BolumBasligi("Olay izi", alt = "Olayları boşlukla ayırarak yazın veya bir örnek seçin")
        BilgiKarti {
            OutlinedTextField(
                value = state.girdi,
                onValueChange = viewModel::girdiDegisti,
                modifier = Modifier.fillMaxWidth(),
                minLines = 2,
                shape = RoundedCornerShape(10.dp),
                placeholder = { Text("login otp_send otp_ok access_data logout", fontFamily = FontFamily.Monospace) },
                textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = viewModel::denetle, modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Denetle") }
                OutlinedButton(
                    onClick = viewModel::temizle, modifier = Modifier.weight(1f).height(46.dp),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("Temizle") }
            }
            state.hata?.let { Text(it, color = KararRenkleri.ihlal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodySmall) }
        }

        state.sonuc?.let { s ->
            BolumBasligi("Sonuç")
            KararKarti(karar = s.sonKarar, baslik = "İz kararı", sagMetin = "|w| = ${s.iz.size}") {
                s.ilkIhlal?.let { ih ->
                    KartIciKutu {
                        Text(
                            "⚠ İlk ihlal: ${ih.politika.kod} · konum ${ih.konum} · ${ih.olay.etiket}",
                            color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium
                        )
                        Text(ih.politika.baslik + " (önceki durum ${ih.oncekiDurum})", color = Color.White, style = MaterialTheme.typography.bodySmall)
                        Text("Tepki: ${ih.tepki.etiket} — ${ih.tepki.aciklama}", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            BolumBasligi("Adım adım durumlar", alt = "Her olaydan sonra beş DFA'nın durumu ve birleşik karar")
            AdimTablosu(s.adimlar)
        }

        BolumBasligi("Örnek izler", alt = "Proje önerisi, Tablo 8 — dokunun, anında denetlensin")
        BilgiKarti(dolgu = false) {
            state.ornekler.forEachIndexed { i, ornek ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                val secili = state.girdi.trim() == ornek
                Row(
                    Modifier.fillMaxWidth()
                        .background(if (secili) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                        .clickable { viewModel.ornekSec(ornek) }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "${i + 1}", Modifier.width(22.dp), style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        ornek, Modifier.weight(1f), fontFamily = FontFamily.Monospace,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun AdimTablosu(adimlar: List<com.khayalsharifli.erisimdenetleyici.domain.model.DenetimAdimi>) {
    val agirlik = listOf(0.45f, 1.9f) + List(5) { 0.7f } + listOf(0.55f)
    BilgiKarti(dolgu = false) {
        Row(
            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(horizontal = 10.dp, vertical = 10.dp)
        ) {
            val basliklar = listOf("#", "olay") + (adimlar.firstOrNull()?.politikaDurumlari?.map { it.kimlik.kod } ?: emptyList()) + listOf("K")
            basliklar.forEachIndexed { i, b ->
                Text(
                    b, Modifier.weight(agirlik[i]), style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer,
                    textAlign = if (i >= 2) TextAlign.Center else TextAlign.Start
                )
            }
        }
        adimlar.forEachIndexed { r, a ->
            if (r > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
            val zemin = if (a.birlesikKarar == Karar.IHLAL) KararRenkleri.ihlal.copy(alpha = 0.10f) else Color.Transparent
            Row(
                Modifier.fillMaxWidth().background(zemin).padding(horizontal = 10.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "${a.konum}", Modifier.weight(agirlik[0]), style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    a.olay?.etiket ?: "ε", Modifier.weight(agirlik[1]), style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                a.politikaDurumlari.forEachIndexed { j, pd ->
                    Text(
                        pd.durumAdi, Modifier.weight(agirlik[2 + j]), style = MaterialTheme.typography.bodySmall,
                        fontFamily = FontFamily.Monospace, color = pd.karar.renk(), textAlign = TextAlign.Center,
                        fontWeight = if (pd.karar == Karar.IHLAL) FontWeight.Bold else FontWeight.Normal, maxLines = 1
                    )
                }
                Box(Modifier.weight(agirlik.last()), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(a.birlesikKarar.renk()))
                }
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Karar.entries.forEach { k ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(k.renk()))
                    Spacer(Modifier.width(5.dp))
                    Text(k.turkce(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Text("K = birleşik karar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
