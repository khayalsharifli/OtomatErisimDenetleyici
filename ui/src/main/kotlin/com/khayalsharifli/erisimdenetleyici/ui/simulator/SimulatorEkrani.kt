package com.khayalsharifli.erisimdenetleyici.ui.simulator

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaKimligi
import com.khayalsharifli.erisimdenetleyici.presentation.simulator.SimulatorViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KararKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KararRozeti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KartIciKutu
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KodRozeti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.renk
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/**
 * Canlı oturum simülatörü: kullanıcı olay düğmelerine basar, beş politika DFA'sı ve
 * minimize birleşik otomat eş zamanlı ilerler; karar ve ihlal anında gösterilir.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SimulatorEkrani(viewModel: SimulatorViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val g = state.gorunum
    val islenen = state.iz.size

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Genel karar
        KararKarti(karar = g.birlesikKarar, baslik = "Oturum kararı", sagMetin = "$islenen olay") {
            KartIciKutu {
                Text("Birleşik durum", color = Color.White.copy(alpha = 0.85f), style = MaterialTheme.typography.labelSmall)
                Text(
                    "⟨${g.birlesikDurumAdi}⟩", color = Color.White, fontFamily = FontFamily.Monospace,
                    style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold
                )
            }
            g.ihlal?.let { ih ->
                KartIciKutu {
                    Text(
                        "⚠ ${ih.politika.kod} ihlali · konum ${ih.konum} · ${ih.olay.etiket}",
                        color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.bodyMedium
                    )
                    Text("Önceki durum: ${ih.oncekiDurum}", color = Color.White, style = MaterialTheme.typography.bodySmall)
                    Text(
                        "Tepki: ${ih.tepki.etiket} — ${ih.tepki.aciklama}",
                        color = Color.White, style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // İz
        BolumBasligi("Oturum izi", alt = "w ∈ Σ*  ·  |w| = $islenen")
        BilgiKarti {
            if (state.iz.isEmpty()) {
                Text(
                    "ε — henüz olay yok. Aşağıdaki düğmelerle olay gönderin.",
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.iz.forEachIndexed { i, o ->
                        val ihlalde = g.ihlal?.konum == i
                        val arka = if (ihlalde) KararRenkleri.ihlal else MaterialTheme.colorScheme.primaryContainer
                        val on = if (ihlalde) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                        Text(
                            "${i}·${o.etiket}", color = on, fontFamily = FontFamily.Monospace,
                            style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false,
                            modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(arka)
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        // Olay düğmeleri
        BolumBasligi("Olay gönder (Σ)", alt = "Kırmızı çerçeveli olaylar mevcut durumda bir politikayı ihlal eder (ön izleme).")
        Olay.entries.chunked(2).forEach { satir ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                satir.forEach { olay ->
                    OlayDugmesi(olay, state.ihlalUretenOlaylar[olay], Modifier.weight(1f)) { viewModel.olayGonder(olay) }
                }
                if (satir.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        OutlinedButton(
            onClick = { viewModel.sifirla() },
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) { Text("Oturumu sıfırla") }

        // Politika durumları
        BolumBasligi("Politika otomatları", alt = "Beş DFA eş zamanlı ilerler")
        BilgiKarti(dolgu = false) {
            g.politikaDurumlari.forEachIndexed { i, pd ->
                if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    KodRozeti(pd.kimlik.kod, pd.karar.renk())
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(
                            pd.kimlik.baslik, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold,
                            maxLines = 2, overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            "durum = ${pd.durumAdi}", style = MaterialTheme.typography.bodySmall,
                            fontFamily = FontFamily.Monospace, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    KararRozeti(pd.karar)
                }
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun OlayDugmesi(olay: Olay, ihlalEden: PolitikaKimligi?, modifier: Modifier, onClick: () -> Unit) {
    val ihlal = ihlalEden != null
    val dugmeModifier = modifier.height(60.dp)
    val icerik: @Composable () -> Unit = {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                olay.etiket, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.bodyMedium, maxLines = 1, softWrap = false
            )
            if (ihlalEden != null) {
                Text("${ihlalEden.kod} ihlali", style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }
    }
    if (ihlal) {
        OutlinedButton(
            onClick = onClick, modifier = dugmeModifier, shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.5.dp, KararRenkleri.ihlal),
            colors = ButtonDefaults.outlinedButtonColors(
                containerColor = KararRenkleri.ihlal.copy(alpha = 0.06f), contentColor = KararRenkleri.ihlal
            ),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) { icerik() }
    } else {
        Button(
            onClick = onClick, modifier = dugmeModifier, shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            contentPadding = PaddingValues(horizontal = 8.dp)
        ) { icerik() }
    }
}
