package com.khayalsharifli.erisimdenetleyici.ui.otomat

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khayalsharifli.erisimdenetleyici.presentation.otomat.OtomatViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.AnahtarDeger
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BasitTablo
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KodRozeti
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/** Otomat bilgisi: politikalar, düzgün ifade denkliği, çarpım/minimizasyon ve cihaz üstü gecikme. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OtomatEkrani(viewModel: OtomatViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.yukleniyor) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Gecikme — en üstte: tek dokunuşla ölçülür
        BolumBasligi("Olay başına gecikme", alt = "Bu cihazda ölçülür (AS2) · 500 iz × ≤40 olay × 5 tur")
        BilgiKarti {
            Button(
                onClick = viewModel::gecikmeyiOlc, enabled = !state.gecikmeOlculuyor,
                modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)
            ) {
                if (state.gecikmeOlculuyor) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(10.dp))
                    Text("Ölçülüyor…")
                } else {
                    Text("Gecikmeyi ölç")
                }
            }
            state.gecikme?.let { g ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OlcumKutusu("Ayrı DFA'lar", "5 tablo okuması", String.format("%.1f", g.ayriDfaNsOlay), Modifier.weight(1f))
                    OlcumKutusu("Minimize çarpım", "1 tablo okuması", String.format("%.1f", g.birlesikDfaNsOlay), Modifier.weight(1f))
                }
                AnahtarDeger("Toplam olay", "${g.olaySayisi}")
                Text(
                    "Her iki kipte de çalışma anı belleği iz uzunluğundan bağımsızdır (O(1)); iz saklanmaz.",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        state.bilesim?.let { b ->
            BolumBasligi("Çarpım otomatı ve minimizasyon", alt = "AS3 · ulaşılabilir çarpım → Hopcroft")
            BasitTablo(
                basliklar = listOf("Bileşim", "∏|Qᵢ|", "Ulaş.", "Min", "Azalma"),
                satirlar = b.adimlar.map { listOf(it.bilesim, "${it.ustSinir}", "${it.ulasilabilir}", "${it.minimum}", "%${it.azalmaYuzdesi}") },
                agirliklar = listOf(1.9f, 1f, 1f, 0.8f, 1f)
            )
            BilgiKarti {
                AnahtarDeger("Ham çarpım durum sayısı", "${b.hamDurum}")
                AnahtarDeger("Minimum birleşik otomat", "${b.minimumDurum} durum")
                AnahtarDeger(
                    "Minimum ≡ ham çarpım?", if (b.minimumHamIleDenk) "✓ Evet" else "✗ HAYIR",
                    degerRengi = if (b.minimumHamIleDenk) KararRenkleri.kabul else KararRenkleri.ihlal
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Text("Tablo belleği", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                AnahtarDeger("Ayrı DFA'lar", "${b.ayriDfaBellekBayt} B")
                AnahtarDeger("Ham çarpım", "${b.hamBellekBayt} B")
                AnahtarDeger("Minimum", "${b.minimumBellekBayt} B")
            }
        }

        BolumBasligi("Düzgün ifade → NFA → DFA → min DFA", alt = "Thompson, altküme inşası, Hopcroft; elle DFA ile denklik")
        BasitTablo(
            basliklar = listOf("Pol.", "NFA", "DFA", "Min", "Elle", "Denk"),
            satirlar = state.denklik.map {
                listOf(it.kimlik.kod, "${it.nfaDurum}", "${it.altkumeDfaDurum}", "${it.minimumDfaDurum}", "${it.elleDfaDurum}", if (it.denk) "✓" else "✗")
            },
            agirliklar = listOf(0.9f, 0.9f, 0.9f, 0.9f, 0.9f, 0.8f),
            hucreRengi = { r, c ->
                if (c == 5) (if (state.denklik[r].denk) KararRenkleri.kabul else KararRenkleri.ihlal) else Color.Unspecified
            }
        )

        BolumBasligi("Politikalar", alt = "Elle tasarlanan DFA'lar")
        state.politikalar.forEach { p ->
            BilgiKarti {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    KodRozeti(p.kimlik.kod)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(p.kimlik.baslik, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "|Q| = ${p.durumSayisi} (çöp dahil)", style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Text(p.kimlik.tanim, style = MaterialTheme.typography.bodySmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    p.durumAdlari.forEach { d ->
                        Text(
                            d, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(MaterialTheme.colorScheme.primaryContainer)
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }
                p.duzgunIfade?.let {
                    Column(
                        Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp)
                    ) {
                        Text("Düzgün ifade", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    }
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun OlcumKutusu(baslik: String, alt: String, deger: String, modifier: Modifier) {
    Column(
        modifier.clip(RoundedCornerShape(12.dp)).background(MaterialTheme.colorScheme.primaryContainer).padding(12.dp)
    ) {
        Text(baslik, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
        Text(alt, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f))
        Spacer(Modifier.height(6.dp))
        Row(verticalAlignment = Alignment.Bottom) {
            Text(deger, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Spacer(Modifier.width(4.dp))
            Text("ns/olay", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer, modifier = Modifier.padding(bottom = 4.dp))
        }
    }
}
