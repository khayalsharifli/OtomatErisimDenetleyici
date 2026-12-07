package com.khayalsharifli.erisimdenetleyici.domain.usecase

import com.khayalsharifli.erisimdenetleyici.domain.model.DenetimAdimi
import com.khayalsharifli.erisimdenetleyici.domain.model.Iz
import com.khayalsharifli.erisimdenetleyici.domain.model.IzDenetimSonucu
import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaKimligi
import com.khayalsharifli.erisimdenetleyici.domain.model.izeCevir
import com.khayalsharifli.erisimdenetleyici.domain.otomat.CarpimOtomati
import com.khayalsharifli.erisimdenetleyici.domain.otomat.DuzgunIfade
import com.khayalsharifli.erisimdenetleyici.domain.politika.BirlesikOtomat
import com.khayalsharifli.erisimdenetleyici.domain.politika.OturumDenetleyicisi
import com.khayalsharifli.erisimdenetleyici.domain.politika.Politika
import com.khayalsharifli.erisimdenetleyici.domain.politika.PolitikaTanimlari

/*
 * USE CASE KATMANI
 * ----------------
 * Uygulamadaki TÜM iş mantığı (if/else, when, döngü) bu dosyadaki use case'lerde ve
 * domain.politika paketindeki otomat tanımlarında yaşar. ViewModel'ler yalnızca use case
 * çağırır; Compose ekranları yalnızca UiState'i çizer. Backend yoktur; her şey yereldir.
 */

// ---------------------------------------------------------------------------------------------
// 1) Canlı oturum simülasyonu
// ---------------------------------------------------------------------------------------------

/** Simülatörde bir güvenlik olayını işler ve denetleyicinin yeni görünümünü döner. */
class OlayIsleUseCase(private val denetleyici: OturumDenetleyicisi) {
    operator fun invoke(olay: Olay): DenetimAdimi = denetleyici.isle(olay)
}

/** Oturumu başlangıç durumuna döndürür. */
class OturumuSifirlaUseCase(private val denetleyici: OturumDenetleyicisi) {
    operator fun invoke(): DenetimAdimi { denetleyici.sifirla(); return denetleyici.anlikGorunum() }
}

/** Denetleyicinin mevcut görünümü (olay işlemeden). */
class AnlikGorunumUseCase(private val denetleyici: OturumDenetleyicisi) {
    operator fun invoke(): DenetimAdimi = denetleyici.anlikGorunum()
}

/**
 * Mevcut durumda hangi olayların güvenli olduğunu hesaplar (ön izleme):
 * bir olay, en az bir politikayı ölü duruma sokacaksa "ihlal üretir" olarak işaretlenir.
 * Kullanıcı arayüzü bu bilgiyi düğmeleri renklendirmek için kullanır; karar yine de verilmez.
 */
class GuvenliOlaylariHesaplaUseCase(
    private val politikalar: List<Politika> = PolitikaTanimlari.tumu
) {
    operator fun invoke(gorunum: DenetimAdimi): Map<Olay, PolitikaKimligi?> {
        return Olay.entries.associateWith { olay ->
            politikalar.firstOrNull { p ->
                val mevcutAd = gorunum.politikaDurumlari.first { it.kimlik == p.kimlik }.durumAdi
                val q = p.dfa.durumAdlari.indexOf(mevcutAd)
                !p.dfa.oluMu(q) && p.dfa.oluMu(p.dfa.adim(q, olay))
            }?.kimlik
        }
    }
}

// ---------------------------------------------------------------------------------------------
// 2) Toplu iz denetimi (çevrimdışı günlük analizi)
// ---------------------------------------------------------------------------------------------

sealed interface IzDenetimCiktisi {
    data class Basarili(val sonuc: IzDenetimSonucu) : IzDenetimCiktisi
    data class Hata(val mesaj: String) : IzDenetimCiktisi
}

/** Metin olarak verilen bir izi baştan sona denetler; her adımın durumunu listeler. */
class IzDenetleUseCase(private val birlesik: BirlesikOtomat) {
    operator fun invoke(metin: String): IzDenetimCiktisi {
        if (metin.isBlank()) return IzDenetimCiktisi.Hata("İz boş. Örnek: login otp_send otp_ok access_data logout")
        val iz: Iz = metin.izeCevir()
            ?: return IzDenetimCiktisi.Hata("Bilinmeyen olay var. Geçerli olaylar: " + Olay.entries.joinToString(", ") { it.etiket })
        val denetleyici = OturumDenetleyicisi(birlesik = birlesik.minimum)
        val adimlar = iz.map { denetleyici.isle(it) }
        val son = adimlar.lastOrNull()?.birlesikKarar ?: Karar.KABUL
        return IzDenetimCiktisi.Basarili(IzDenetimSonucu(iz, adimlar, son, denetleyici.ihlal))
    }
}

/** Proje önerisindeki örnek izler (Tablo 8). */
class OrnekIzleriGetirUseCase {
    operator fun invoke(): List<String> = listOf(
        "login otp_send otp_ok authorize access_data logout",
        "login access_data logout",
        "login otp_send otp_fail otp_send otp_fail otp_send otp_fail lock logout",
        "login otp_send otp_fail otp_send otp_fail otp_send otp_fail access_data logout",
        "login otp_send otp_ok timeout access_data logout",
        "login otp_send otp_ok timeout login otp_send otp_ok access_data logout",
        "login otp_send otp_ok transfer logout",
        "login otp_send otp_ok authorize transfer transfer logout"
    )
}

// ---------------------------------------------------------------------------------------------
// 3) Otomat bilgisi: bileşim, minimizasyon, düzgün ifade denkliği
// ---------------------------------------------------------------------------------------------

data class PolitikaOzeti(
    val kimlik: PolitikaKimligi,
    val durumSayisi: Int,          // çöp dahil
    val durumAdlari: List<String>,
    val duzgunIfade: String?,
    val dot: String
)

/** Her politikanın DFA özetini verir. */
class PolitikaOzetleriniGetirUseCase(private val politikalar: List<Politika> = PolitikaTanimlari.tumu) {
    operator fun invoke(): List<PolitikaOzeti> = politikalar.map { p ->
        PolitikaOzeti(p.kimlik, p.dfa.durumSayisi, p.dfa.durumAdlari, p.duzgunIfade, p.dfa.dot(p.kimlik.kod))
    }
}

data class BilesimRaporu(
    val adimlar: List<BirlesikOtomat.BilesimAdimi>,
    val hamDurum: Int,
    val minimumDurum: Int,
    val hamBellekBayt: Int,
    val minimumBellekBayt: Int,
    val ayriDfaBellekBayt: Int,
    val minimumHamIleDenk: Boolean
)

/** Çarpım otomatının büyümesi ve minimizasyonun etkisi (AS3). */
class BilesimRaporuUseCase(
    private val birlesik: BirlesikOtomat,
    private val politikalar: List<Politika> = PolitikaTanimlari.tumu
) {
    operator fun invoke(): BilesimRaporu = BilesimRaporu(
        adimlar = birlesik.bilesimAdimlari,
        hamDurum = birlesik.hamCarpim.durumSayisi,
        minimumDurum = birlesik.minimum.durumSayisi,
        hamBellekBayt = birlesik.hamCarpim.tabloBellegiBayt,
        minimumBellekBayt = birlesik.minimum.tabloBellegiBayt,
        ayriDfaBellekBayt = politikalar.sumOf { it.dfa.tabloBellegiBayt },
        minimumHamIleDenk = birlesik.minimumHamIleDenk
    )
}

data class DenklikSatiri(
    val kimlik: PolitikaKimligi,
    val nfaDurum: Int,
    val altkumeDfaDurum: Int,
    val minimumDfaDurum: Int,
    val elleDfaDurum: Int,
    val denk: Boolean
)

/** Düzgün ifade → NFA → DFA → minimum DFA zinciri ve elle tasarlanan DFA ile denklik (AS1). */
class DuzgunIfadeDenkligiUseCase(private val politikalar: List<Politika> = PolitikaTanimlari.tumu) {
    operator fun invoke(): List<DenklikSatiri> = politikalar.mapNotNull { p ->
        val ifade = p.duzgunIfade ?: return@mapNotNull null
        val donusum = DuzgunIfade.dfaYap(ifade)
        DenklikSatiri(
            kimlik = p.kimlik,
            nfaDurum = donusum.nfaDurum,
            altkumeDfaDurum = donusum.altkumeDfaDurum,
            minimumDfaDurum = donusum.minimumDfa.durumSayisi,
            elleDfaDurum = p.dfa.durumSayisi,
            denk = CarpimOtomati.denkMi(donusum.minimumDfa, p.dfa)
        )
    }
}

// ---------------------------------------------------------------------------------------------
// 4) Performans: olay başına gecikme (cihaz üzerinde ölçüm)
// ---------------------------------------------------------------------------------------------

data class GecikmeOlcumu(
    val olaySayisi: Int,
    val ayriDfaNsOlay: Double,
    val birlesikDfaNsOlay: Double
)

/**
 * Rastgele geçerli izler üzerinde ayrı DFA'lar ve minimize birleşik DFA için olay başına
 * gecikmeyi ölçer. Geçerli izler, birleşik otomat üzerinde yalnızca canlı durumlardan geçen
 * rastgele yürüyüşle üretilir.
 */
class GecikmeOlcUseCase(
    private val birlesik: BirlesikOtomat,
    private val politikalar: List<Politika> = PolitikaTanimlari.tumu
) {
    operator fun invoke(izSayisi: Int = 500, izUzunlugu: Int = 40, tekrar: Int = 5): GecikmeOlcumu {
        val izler = GecerliIzUretici(birlesik).uret(izSayisi, izUzunlugu)
        val toplamOlay = izler.sumOf { it.size }

        // Isınma
        repeat(2) { calistirAyri(izler); calistirBirlesik(izler) }

        var ayriToplam = 0L; var birlesikToplam = 0L
        repeat(tekrar) {
            ayriToplam += calistirAyri(izler)
            birlesikToplam += calistirBirlesik(izler)
        }
        return GecikmeOlcumu(
            olaySayisi = toplamOlay,
            ayriDfaNsOlay = ayriToplam.toDouble() / tekrar / toplamOlay,
            birlesikDfaNsOlay = birlesikToplam.toDouble() / tekrar / toplamOlay
        )
    }

    private fun calistirAyri(izler: List<Iz>): Long {
        val dfalar = politikalar.map { it.dfa }
        val t0 = System.nanoTime()
        var toplam = 0
        for (iz in izler) {
            val durum = IntArray(dfalar.size) { dfalar[it].baslangic }
            for (o in iz) for (i in dfalar.indices) durum[i] = dfalar[i].gecis[durum[i]][o.ordinal]
            toplam += durum[0]
        }
        val sure = System.nanoTime() - t0
        if (toplam == Int.MIN_VALUE) println(toplam)    // sonucun optimize edilip atılmasını önler
        return sure
    }

    private fun calistirBirlesik(izler: List<Iz>): Long {
        val dfa = birlesik.minimum
        val t0 = System.nanoTime()
        var toplam = 0
        for (iz in izler) {
            var q = dfa.baslangic
            for (o in iz) q = dfa.gecis[q][o.ordinal]
            toplam += q
        }
        val sure = System.nanoTime() - t0
        if (toplam == Int.MIN_VALUE) println(toplam)
        return sure
    }
}

/** Birleşik otomat üzerinde rastgele yürüyüşle geçerli (ihlalsiz) izler üretir. */
class GecerliIzUretici(private val birlesik: BirlesikOtomat, tohum: Long = 42L) {
    private val rastgele = kotlin.random.Random(tohum)

    fun uret(adet: Int, uzunluk: Int): List<Iz> {
        val dfa = birlesik.minimum
        return List(adet) {
            val iz = ArrayList<Olay>(uzunluk)
            var q = dfa.baslangic
            for (adim in 0 until uzunluk) {
                val adaylar = Olay.entries.filter { o -> !dfa.oluMu(dfa.adim(q, o)) }
                // Canlı bir halefi olmayan duruma (ör. sonlandırılmış oturum) ulaşıldıysa iz burada biter.
                if (adaylar.isEmpty()) break
                val secim = adaylar[rastgele.nextInt(adaylar.size)]
                iz.add(secim); q = dfa.adim(q, secim)
            }
            iz
        }
    }
}
