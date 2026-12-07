package com.khayalsharifli.erisimdenetleyici.domain

import com.khayalsharifli.erisimdenetleyici.domain.model.Karar
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaKimligi
import com.khayalsharifli.erisimdenetleyici.domain.model.Tepki
import com.khayalsharifli.erisimdenetleyici.domain.politika.BirlesikOtomat
import com.khayalsharifli.erisimdenetleyici.domain.usecase.BilesimRaporuUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.DuzgunIfadeDenkligiUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.IzDenetimCiktisi
import com.khayalsharifli.erisimdenetleyici.domain.usecase.IzDenetleUseCase
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Raporun Tablo 4, Tablo 6 ve Tablo 8 sonuçlarını yeniden üreten birim testleri.
 * Çalıştırma: ./gradlew :domain:test
 */
class DomainTest {

    private val birlesik = BirlesikOtomat()
    private val denetle = IzDenetleUseCase(birlesik)

    private fun sonuc(iz: String) = (denetle(iz) as IzDenetimCiktisi.Basarili).sonuc

    @Test
    fun `carpim otomati ve minimizasyon - Tablo 6`() {
        val rapor = BilesimRaporuUseCase(birlesik)()
        val beklenen = listOf(
            Triple(3, 3, 3), Triple(18, 17, 9), Triple(54, 42, 12), Triple(162, 114, 18), Triple(486, 268, 22)
        )
        rapor.adimlar.forEachIndexed { i, adim ->
            assertEquals(beklenen[i].first, adim.ustSinir)
            assertEquals(beklenen[i].second, adim.ulasilabilir)
            assertEquals(beklenen[i].third, adim.minimum)
        }
        assertEquals(268, rapor.hamDurum)
        assertEquals(22, rapor.minimumDurum)
        assertTrue("minimum otomat ham çarpımla denk olmalı", rapor.minimumHamIleDenk)
    }

    @Test
    fun `duzgun ifadeler elle tasarlanan DFA'larla denk - Tablo 4`() {
        val satirlar = DuzgunIfadeDenkligiUseCase()()
        assertEquals(5, satirlar.size)
        satirlar.forEach { s ->
            assertTrue("${s.kimlik} düzgün ifadesi DFA ile denk olmalı", s.denk)
            assertEquals(s.elleDfaDurum, s.minimumDfaDurum)
        }
    }

    @Test
    fun `ornek izler - Tablo 8`() {
        assertEquals(Karar.KABUL, sonuc("login otp_send otp_ok authorize access_data logout").sonKarar)

        sonuc("login access_data logout").let {
            assertEquals(Karar.IHLAL, it.sonKarar)
            assertEquals(PolitikaKimligi.P1, it.ilkIhlal!!.politika)
            assertEquals(1, it.ilkIhlal!!.konum)
            assertEquals(Tepki.YENIDEN_KIMLIK_DOGRULAMA, it.ilkIhlal!!.tepki)
        }

        assertEquals(Karar.KABUL, sonuc("login otp_send otp_fail otp_send otp_fail otp_send otp_fail lock logout").sonKarar)

        sonuc("login otp_send otp_fail otp_send otp_fail otp_send otp_fail access_data logout").let {
            assertEquals(Karar.IHLAL, it.sonKarar)
            assertEquals(PolitikaKimligi.P1, it.ilkIhlal!!.politika)
            assertEquals(7, it.ilkIhlal!!.konum)
        }

        sonuc("login otp_send otp_ok timeout access_data logout").let {
            assertEquals(Karar.IHLAL, it.sonKarar)
            assertEquals(PolitikaKimligi.P1, it.ilkIhlal!!.politika)
            assertEquals(4, it.ilkIhlal!!.konum)
        }

        assertEquals(Karar.KABUL, sonuc("login otp_send otp_ok timeout login otp_send otp_ok access_data logout").sonKarar)

        sonuc("login otp_send otp_ok transfer logout").let {
            assertEquals(Karar.IHLAL, it.sonKarar)
            assertEquals(PolitikaKimligi.P4, it.ilkIhlal!!.politika)
            assertEquals(3, it.ilkIhlal!!.konum)
            assertEquals(Tepki.OLAYI_BASTIR, it.ilkIhlal!!.tepki)
        }

        sonuc("login otp_send otp_ok authorize transfer transfer logout").let {
            assertEquals(Karar.KABUL, it.sonKarar)
            assertNull(it.ilkIhlal)
        }
    }

    @Test
    fun `oturum devam ederken karar BEKLEMEDE`() {
        val s = sonuc("login otp_send otp_ok")
        assertEquals(Karar.BEKLEMEDE, s.sonKarar)
        assertNull(s.ilkIhlal)
    }

    @Test
    fun `ayri DFA kararlari ile birlesik DFA karari her adimda uyusur`() {
        val izler = listOf(
            "login otp_send otp_ok authorize access_data logout",
            "login access_data logout",
            "login otp_send otp_ok timeout access_data logout",
            "login otp_send otp_fail otp_send otp_fail otp_send otp_fail otp_fail"
        )
        for (iz in izler) for (adim in sonuc(iz).adimlar) {
            val ayriIhlal = adim.politikaDurumlari.any { it.karar == Karar.IHLAL }
            val ayriKabul = adim.politikaDurumlari.all { it.karar == Karar.KABUL }
            val beklenen = when {
                ayriIhlal -> Karar.IHLAL
                ayriKabul -> Karar.KABUL
                else -> Karar.BEKLEMEDE
            }
            assertEquals("iz=$iz konum=${adim.konum}", beklenen, adim.birlesikKarar)
        }
    }

    @Test
    fun `gecikme olcumu cokmeden calisir ve izler gecerlidir`() {
        // Regresyon: canlı halefi olmayan bir duruma ulaşan yürüyüş Random.nextInt(0) ile çöküyordu.
        val izler = com.khayalsharifli.erisimdenetleyici.domain.usecase.GecerliIzUretici(birlesik).uret(500, 40)
        val dfa = birlesik.minimum
        izler.forEach { iz ->
            var q = dfa.baslangic
            iz.forEach { o -> q = dfa.adim(q, o); assertTrue(!dfa.oluMu(q)) }
        }
        val olcum = com.khayalsharifli.erisimdenetleyici.domain.usecase.GecikmeOlcUseCase(birlesik)(izSayisi = 50, izUzunlugu = 40, tekrar = 1)
        assertTrue(olcum.olaySayisi > 0)
    }
}
