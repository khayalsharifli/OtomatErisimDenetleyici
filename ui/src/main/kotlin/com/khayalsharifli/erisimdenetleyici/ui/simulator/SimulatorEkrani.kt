package com.khayalsharifli.erisimdenetleyici.ui.simulator

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.presentation.simulator.SimulatorViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KararRozeti
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/**
 * Canlı oturum simülatörü: kullanıcı olay düğmelerine basar, beş politika DFA'sı ve
 * minimize birleşik otomat eş zamanlı ilerler; karar ve ihlal anında gösterilir.
 */
@Composable
fun SimulatorEkrani(viewModel: SimulatorViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val g = state.gorunum

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Genel karar
        BilgiKarti {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Oturum kararı", style = MaterialTheme.typography.labelMedium)
                    Text("Birleşik durum: ${g.birlesikDurumAdi}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    Text("İşlenen olay: ${g.konum + (if (g.olay == null) 0 else 1)}", style = MaterialTheme.typography.bodySmall)
                }
                KararRozeti(g.birlesikKarar, buyuk = true)
            }
            g.ihlal?.let { ih ->
                Spacer(Modifier.height(4.dp))
                Text(
                    "⚠ ${ih.politika.kod} ihlali — konum ${ih.konum} (${ih.olay.etiket}), önceki durum ${ih.oncekiDurum}",
                    color = KararRenkleri.ihlal, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium
                )
                Text("Düzeltici tepki: ${ih.tepki.etiket} — ${ih.tepki.aciklama}", style = MaterialTheme.typography.bodySmall)
            }
        }

        // İz
        BolumBasligi("Oturum izi (w ∈ Σ*)")
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            if (state.iz.isEmpty()) Text("ε  (henüz olay yok)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            state.iz.forEachIndexed { i, o ->
                val ihlalKonumu = g.ihlal?.konum
                val arka = if (ihlalKonumu == i) KararRenkleri.ihlal else MaterialTheme.colorScheme.primaryContainer
                val on = if (ihlalKonumu == i) androidx.compose.ui.graphics.Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                Text(
                    o.etiket, color = on, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(arka).padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }

        // Politika durumları
        BolumBasligi("Politika otomatları")
        g.politikaDurumlari.forEach { pd ->
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(MaterialTheme.colorScheme.surfaceVariant).padding(10.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("${pd.kimlik.kod} · ${pd.kimlik.baslik}", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text("durum = ${pd.durumAdi}", style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
                Spacer(Modifier.width(8.dp))
                KararRozeti(pd.karar)
            }
        }

        // Olay düğmeleri
        BolumBasligi("Olay gönder (Σ)")
        Text(
            "Kırmızı düğmeler mevcut durumda bir politikayı ihlal eder (ön izleme); denetleyici yine de olayı işler.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxWidth().height(300.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            userScrollEnabled = false
        ) {
            items(Olay.entries) { olay ->
                val ihlalEden = state.ihlalUretenOlaylar[olay]
                val renk = if (ihlalEden != null) KararRenkleri.ihlal else MaterialTheme.colorScheme.primary
                Button(
                    onClick = { viewModel.olayGonder(olay) },
                    colors = ButtonDefaults.buttonColors(containerColor = renk),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(olay.etiket, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
                        if (ihlalEden != null) Text("→ ${ihlalEden.kod} ihlali", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
        }

        OutlinedButton(onClick = { viewModel.sifirla() }, modifier = Modifier.fillMaxWidth()) {
            Text("Oturumu sıfırla")
        }
    }
}
