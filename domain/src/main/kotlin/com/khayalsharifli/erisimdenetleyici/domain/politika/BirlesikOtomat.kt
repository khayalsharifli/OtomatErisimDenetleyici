package com.khayalsharifli.erisimdenetleyici.domain.politika

import com.khayalsharifli.erisimdenetleyici.domain.otomat.CarpimOtomati
import com.khayalsharifli.erisimdenetleyici.domain.otomat.Dfa
import com.khayalsharifli.erisimdenetleyici.domain.otomat.HopcroftMinimizasyon

/**
 * Tüm politikalara uyan izlerin dili  L = L(P1) ∩ … ∩ L(P5).
 * Çarpım otomatı artımlı kurulur (P1, P1×P2, …) ve her adımda Hopcroft ile minimize edilir.
 * Sonuç bir kez hesaplanıp tembel olarak saklanır; uygulama boyunca yeniden kurulmaz.
 */
class BirlesikOtomat(private val politikalar: List<Politika> = PolitikaTanimlari.tumu) {

    data class BilesimAdimi(
        val bilesim: String,        // "P1×P2×P3"
        val ustSinir: Int,          // ∏|Qᵢ|  (Yu, 2001)
        val ulasilabilir: Int,      // çarpımda fiilen ulaşılan durum sayısı
        val minimum: Int            // Hopcroft sonrası
    ) {
        val azalmaYuzdesi: Int get() = if (ulasilabilir == 0) 0 else ((1 - minimum.toDouble() / ulasilabilir) * 100).toInt()
    }

    /** Artımlı bileşim istatistikleri. */
    val bilesimAdimlari: List<BilesimAdimi> by lazy {
        val sonuc = ArrayList<BilesimAdimi>()
        var birikim: Dfa? = null
        var ustSinir = 1
        val adlar = ArrayList<String>()
        for (p in politikalar) {
            adlar.add(p.kimlik.kod)
            ustSinir *= p.dfa.durumSayisi
            val ham = birikim?.let { CarpimOtomati.carpim(it, p.dfa) } ?: p.dfa
            val min = HopcroftMinimizasyon.minimize(ham)
            sonuc.add(BilesimAdimi(adlar.joinToString("×"), ustSinir, ham.durumSayisi, min.durumSayisi))
            birikim = ham
        }
        sonuc
    }

    /** Ham (minimize edilmemiş, yalnızca ulaşılabilir) çarpım otomatı. */
    val hamCarpim: Dfa by lazy { CarpimOtomati.kesisim(politikalar.map { it.dfa }) }

    /** Minimize birleşik otomat — çalışma zamanı denetleyicisinin kullandığı otomat. */
    val minimum: Dfa by lazy { HopcroftMinimizasyon.minimize(hamCarpim) }

    /** Minimize otomatın ham çarpımla denkliği (kendi kendini doğrulama). */
    val minimumHamIleDenk: Boolean by lazy { CarpimOtomati.denkMi(hamCarpim, minimum) }
}
