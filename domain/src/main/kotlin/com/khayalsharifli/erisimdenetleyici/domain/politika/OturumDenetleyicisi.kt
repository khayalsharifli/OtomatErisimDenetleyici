package com.khayalsharifli.erisimdenetleyici.domain.politika

import com.khayalsharifli.erisimdenetleyici.domain.model.DenetimAdimi
import com.khayalsharifli.erisimdenetleyici.domain.model.Ihlal
import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaDurumu
import com.khayalsharifli.erisimdenetleyici.domain.otomat.Dfa

/**
 * Çevrimiçi (online) uyumluluk denetleyicisi — Schneider (2000) güvenlik otomatı +
 * Bauer ve diğ. (2011) üç değerli anlam.
 *
 * Çalışma anı durumu yalnızca birkaç tamsayıdır: her politika için bir DFA durumu ve
 * birleşik otomat için bir durum. İz saklanmaz; bellek iz uzunluğundan bağımsızdır (O(1)).
 * Her olayda δ bir kez uygulanır (olay başına O(1)).
 */
class OturumDenetleyicisi(
    private val politikalar: List<Politika> = PolitikaTanimlari.tumu,
    private val birlesik: Dfa
) {
    private val ayriDurumlar = IntArray(politikalar.size) { politikalar[it].dfa.baslangic }
    private var birlesikDurum = birlesik.baslangic
    private var konum = 0
    private var ilkIhlal: Ihlal? = null

    val olayKonumu: Int get() = konum
    val ihlal: Ihlal? get() = ilkIhlal

    fun sifirla() {
        for (i in politikalar.indices) ayriDurumlar[i] = politikalar[i].dfa.baslangic
        birlesikDurum = birlesik.baslangic
        konum = 0
        ilkIhlal = null
    }

    /** Mevcut (olay işlenmeden) görünüm. */
    fun anlikGorunum(): DenetimAdimi = DenetimAdimi(
        konum = konum,
        olay = null,
        politikaDurumlari = politikaDurumlari(),
        birlesikDurumAdi = birlesik.durumAdlari[birlesikDurum],
        birlesikKarar = karar(birlesik, birlesikDurum),
        ihlal = ilkIhlal
    )

    /** Bir olayı işler; tüm otomatları bir adım ilerletir ve kararı döner. */
    fun isle(olay: Olay): DenetimAdimi {
        for (i in politikalar.indices) {
            val dfa = politikalar[i].dfa
            val onceki = ayriDurumlar[i]
            val sonraki = dfa.adim(onceki, olay)
            ayriDurumlar[i] = sonraki
            // İlk ihlal: daha önce canlı olan bir otomat ölü duruma girdiyse (politika sırasına göre ilk)
            if (ilkIhlal == null && !dfa.oluMu(onceki) && dfa.oluMu(sonraki)) {
                val kimlik = politikalar[i].kimlik
                ilkIhlal = Ihlal(kimlik, konum, olay, dfa.durumAdlari[onceki], kimlik.tepki)
            }
        }
        birlesikDurum = birlesik.adim(birlesikDurum, olay)
        val adim = DenetimAdimi(
            konum = konum,
            olay = olay,
            politikaDurumlari = politikaDurumlari(),
            birlesikDurumAdi = birlesik.durumAdlari[birlesikDurum],
            birlesikKarar = karar(birlesik, birlesikDurum),
            ihlal = ilkIhlal
        )
        konum++
        return adim
    }

    private fun politikaDurumlari(): List<PolitikaDurumu> = politikalar.indices.map { i ->
        val dfa = politikalar[i].dfa
        PolitikaDurumu(politikalar[i].kimlik, dfa.durumAdlari[ayriDurumlar[i]], karar(dfa, ayriDurumlar[i]))
    }

    /** Üç değerli karar: ölü → IHLAL, kabul → KABUL, aksi hâlde BEKLEMEDE. */
    private fun karar(dfa: Dfa, durum: Int): Karar = when {
        dfa.oluMu(durum) -> Karar.IHLAL
        dfa.kabul[durum] -> Karar.KABUL
        else -> Karar.BEKLEMEDE
    }
}
