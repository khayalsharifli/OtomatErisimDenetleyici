package com.khayalsharifli.erisimdenetleyici.ui.otomat

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.khayalsharifli.erisimdenetleyici.presentation.otomat.OtomatViewModel
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.AnahtarDeger
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BasitTablo
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BilgiKarti
import com.khayalsharifli.erisimdenetleyici.ui.bilesen.BolumBasligi

/** Otomat bilgisi: politikalar, düzgün ifade denkliği, çarpım/minimizasyon ve cihaz üstü gecikme. */
@Composable
fun OtomatEkrani(viewModel: OtomatViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    if (state.yukleniyor) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
        return
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BolumBasligi("Politikalar (elle tasarlanan DFA'lar)")
        state.politikalar.forEach { p ->
            BilgiKarti {
                Text("${p.kimlik.kod} · ${p.kimlik.baslik}", fontWeight = FontWeight.SemiBold)
                Text(p.kimlik.tanim, style = MaterialTheme.typography.bodySmall)
                AnahtarDeger("|Q| (çöp dahil)", p.durumSayisi.toString())
                AnahtarDeger("Durumlar", p.durumAdlari.joinToString(" "), tekTip = true)
                p.duzgunIfade?.let {
                    Text("Düzgün ifade:", style = MaterialTheme.typography.labelSmall)
                    Text(it, style = MaterialTheme.typography.bodySmall, fontFamily = FontFamily.Monospace)
                }
            }
        }

        BolumBasligi("Düzgün ifade → NFA → DFA → minimum DFA (Thompson, altküme, Hopcroft)")
        BasitTablo(
            basliklar = listOf("Pol.", "NFA", "DFA", "Min", "Elle", "Denk"),
            satirlar = state.denklik.map {
                listOf(it.kimlik.kod, "${it.nfaDurum}", "${it.altkumeDfaDurum}", "${it.minimumDfaDurum}", "${it.elleDfaDurum}", if (it.denk) "Evet" else "HAYIR")
            },
            agirliklar = listOf(0.8f, 0.8f, 0.8f, 0.8f, 0.8f, 1f)
        )

        state.bilesim?.let { b ->
            BolumBasligi("Çarpım otomatı ve minimizasyon (AS3)")
            BasitTablo(
                basliklar = listOf("Bileşim", "∏|Qᵢ|", "Ulaşılabilir", "Hopcroft", "Azalma"),
                satirlar = b.adimlar.map { listOf(it.bilesim, "${it.ustSinir}", "${it.ulasilabilir}", "${it.minimum}", "%${it.azalmaYuzdesi}") },
                agirliklar = listOf(2.2f, 0.9f, 1.3f, 1.1f, 1f)
            )
            BilgiKarti {
                AnahtarDeger("Ham çarpım durum sayısı", "${b.hamDurum}")
                AnahtarDeger("Minimum birleşik otomat", "${b.minimumDurum} durum")
                AnahtarDeger("Minimum ≡ ham çarpım?", if (b.minimumHamIleDenk) "Evet (denklik sınaması)" else "HAYIR")
                AnahtarDeger("Tablo belleği — ayrı DFA'lar", "${b.ayriDfaBellekBayt} bayt")
                AnahtarDeger("Tablo belleği — ham çarpım", "${b.hamBellekBayt} bayt")
                AnahtarDeger("Tablo belleği — minimum", "${b.minimumBellekBayt} bayt")
            }
        }

        BolumBasligi("Olay başına gecikme (bu cihazda, AS2)")
        Button(onClick = viewModel::gecikmeyiOlc, enabled = !state.gecikmeOlculuyor, modifier = Modifier.fillMaxWidth()) {
            Text(if (state.gecikmeOlculuyor) "Ölçülüyor…" else "Gecikmeyi ölç (500 iz × 40 olay × 5 tur)")
        }
        state.gecikme?.let { g ->
            BilgiKarti {
                AnahtarDeger("Toplam olay", "${g.olaySayisi}")
                AnahtarDeger("Ayrı DFA'lar (5 tablo okuması)", String.format("%.1f ns/olay", g.ayriDfaNsOlay))
                AnahtarDeger("Minimize çarpım DFA (1 okuma)", String.format("%.1f ns/olay", g.birlesikDfaNsOlay))
                Text(
                    "Her iki kipte de çalışma anı belleği iz uzunluğundan bağımsızdır (O(1)); iz saklanmaz.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    }
}
