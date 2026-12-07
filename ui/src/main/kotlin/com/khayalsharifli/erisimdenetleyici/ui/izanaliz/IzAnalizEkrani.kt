package com.khayalsharifli.erisimdenetleyici.ui.izanaliz

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.presentation.izanaliz.IzAnalizViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.KararRozeti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.renk
import com.khayalsharifli.erisimdenetleyici.ui.tema.KararRenkleri

/** Çevrimdışı iz analizi: bir olay günlüğü yapıştırılır, her adım için otomat durumları listelenir. */
@Composable
fun IzAnalizEkrani(viewModel: IzAnalizViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BolumBasligi("Olay izi")
        OutlinedTextField(
            value = state.girdi,
            onValueChange = viewModel::girdiDegisti,
            modifier = Modifier.fillMaxWidth(),
            minLines = 3,
            placeholder = { Text("login otp_send otp_ok access_data logout") },
            textStyle = MaterialTheme.typography.bodyMedium.copy(fontFamily = FontFamily.Monospace)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = viewModel::denetle, modifier = Modifier.weight(1f)) { Text("Denetle") }
            OutlinedButton(onClick = viewModel::temizle) { Text("Temizle") }
        }

        BolumBasligi("Örnek izler (proje önerisi, Tablo 8)")
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            state.ornekler.forEach { ornek ->
                AssistChip(
                    onClick = { viewModel.ornekSec(ornek) },
                    label = { Text(ornek, fontFamily = FontFamily.Monospace, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        state.hata?.let { Text(it, color = KararRenkleri.ihlal, fontWeight = FontWeight.SemiBold) }

        state.sonuc?.let { s ->
            BolumBasligi("Sonuç")
            BilgiKarti {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("|w| = ${s.iz.size} olay", style = MaterialTheme.typography.bodyMedium)
                    KararRozeti(s.sonKarar, buyuk = true)
                }
                s.ilkIhlal?.let { ih ->
                    Text(
                        "İlk ihlal: ${ih.politika.kod} (${ih.politika.baslik}) — konum ${ih.konum}, olay ${ih.olay.etiket}, önceki durum ${ih.oncekiDurum}",
                        color = KararRenkleri.ihlal, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold
                    )
                    Text("Tepki: ${ih.tepki.etiket} — ${ih.tepki.aciklama}", style = MaterialTheme.typography.bodySmall)
                }
            }

            BolumBasligi("Adım adım durumlar")
            // Başlık satırı
            Row(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.primaryContainer).padding(6.dp)) {
                Text("#", Modifier.weight(0.5f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                Text("olay", Modifier.weight(1.6f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                s.adimlar.firstOrNull()?.politikaDurumlari?.forEach {
                    Text(it.kimlik.kod, Modifier.weight(0.8f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                }
                Text("karar", Modifier.weight(1.2f), style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
            }
            s.adimlar.forEach { a ->
                val satirRenk = if (a.birlesikKarar == Karar.IHLAL) KararRenkleri.ihlal.copy(alpha = 0.12f) else androidx.compose.ui.graphics.Color.Transparent
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(4.dp)).background(satirRenk).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("${a.konum}", Modifier.weight(0.5f), style = MaterialTheme.typography.bodySmall)
                    Text(a.olay?.etiket ?: "", Modifier.weight(1.6f), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                    a.politikaDurumlari.forEach { pd ->
                        Text(pd.durumAdi, Modifier.weight(0.8f), style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace, color = pd.karar.renk())
                    }
                    Text(a.birlesikKarar.etiket, Modifier.weight(1.2f), style = MaterialTheme.typography.labelSmall, color = a.birlesikKarar.renk(), fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
