package com.khayalsharifli.erisimdenetleyici.domain.politika

import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay.*
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaKimligi
import com.khayalsharifli.erisimdenetleyici.domain.otomat.Dfa

/**
 * Bir erişim politikası = elle tasarlanmış DFA + (varsa) eşdeğer düzgün ifade.
 * Çöp durumu her otomatta "⊥" adıyla açıkça yer alır; gösterilmeyen her geçiş ⊥'ye gider.
 */
data class Politika(
    val kimlik: PolitikaKimligi,
    val dfa: Dfa,
    val duzgunIfade: String?
)

/**
 * P1 … P5 politikalarının biçimsel tanımları.
 * Bu tanımlar projenin tek "doğruluk kaynağıdır": tüm if/else mantığı burada, tek yerde ve
 * test edilebilir biçimde toplanmıştır; uygulama kodunun geri kalanı yalnızca δ'yı uygular.
 */
object PolitikaTanimlari {

    private const val COP = "⊥"
    private val R = Olay.sifirlayanlar   // {timeout, logout, lock}

    /** P1 — Hassas erişimden önce OTP.  U: kimliksiz, A: OTP ile doğrulanmış. */
    val p1: Politika = Politika(
        PolitikaKimligi.P1,
        Dfa.kur(listOf("U", "A", COP), baslangic = "U", kabul = setOf("U", "A")) { q, a ->
            when (q) {
                "U" -> when (a) { OTP_OK -> "A"; ACCESS_DATA, TRANSFER -> COP; else -> "U" }
                "A" -> if (a in R) "U" else "A"
                else -> COP
            }
        },
        "( [^otp_ok access_data transfer] | otp_ok [^timeout logout lock]* [timeout logout lock] )* ( otp_ok [^timeout logout lock]* )?"
    )

    /** P2 — Üç başarısız OTP sonrası kilit.  F0..F3: ardışık başarısız sayacı, L: kilitli. */
    val p2: Politika = Politika(
        PolitikaKimligi.P2,
        Dfa.kur(listOf("F0", "F1", "F2", "F3", "L", COP), baslangic = "F0", kabul = setOf("F0", "F1", "F2", "F3", "L")) { q, a ->
            when (q) {
                "L" -> if (a == LOGOUT) "L" else COP
                "F3" -> if (a == LOCK) "L" else COP
                "F0", "F1", "F2" -> when (a) {
                    LOCK -> "L"
                    OTP_OK -> "F0"
                    OTP_FAIL -> "F" + (q[1].digitToInt() + 1)
                    else -> q
                }
                else -> COP
            }
        },
        "( [^otp_fail otp_ok lock] | otp_ok | otp_fail [^otp_fail otp_ok lock]* otp_ok | otp_fail [^otp_fail otp_ok lock]* otp_fail [^otp_fail otp_ok lock]* otp_ok )* " +
            "( eps | otp_fail [^otp_fail otp_ok lock]* | otp_fail [^otp_fail otp_ok lock]* otp_fail [^otp_fail otp_ok lock]* | otp_fail [^otp_fail otp_ok lock]* otp_fail [^otp_fail otp_ok lock]* otp_fail | ( eps | otp_fail [^otp_fail otp_ok lock]* | otp_fail [^otp_fail otp_ok lock]* otp_fail [^otp_fail otp_ok lock]* | otp_fail [^otp_fail otp_ok lock]* otp_fail [^otp_fail otp_ok lock]* otp_fail ) lock logout* )"
    )

    /** P3 — Zaman aşımından sonra yeniden giriş.  ACT: etkin, EXP: süresi dolmuş. */
    val p3: Politika = Politika(
        PolitikaKimligi.P3,
        Dfa.kur(listOf("ACT", "EXP", COP), baslangic = "ACT", kabul = setOf("ACT", "EXP")) { q, a ->
            when (q) {
                "ACT" -> if (a == TIMEOUT) "EXP" else "ACT"
                "EXP" -> when (a) { LOGIN, LOGOUT -> "ACT"; TIMEOUT -> "EXP"; else -> COP }
                else -> COP
            }
        },
        "( [^timeout] | timeout timeout* ( login | logout ) )* timeout*"
    )

    /** P4 — Transferden önce yetkilendirme.  NA: yetkisiz, AU: yetkili. */
    val p4: Politika = Politika(
        PolitikaKimligi.P4,
        Dfa.kur(listOf("NA", "AU", COP), baslangic = "NA", kabul = setOf("NA", "AU")) { q, a ->
            when (q) {
                "NA" -> when (a) { AUTHORIZE -> "AU"; TRANSFER -> COP; else -> "NA" }
                "AU" -> if (a in R) "NA" else "AU"
                else -> COP
            }
        },
        "( [^authorize transfer] | authorize [^timeout logout lock]* [timeout logout lock] )* ( authorize [^timeout logout lock]* )?"
    )

    /** P5 — Oturum bütünlüğü.  OUT: oturum dışı (tek kabul durumu), IN: oturum açık. */
    val p5: Politika = Politika(
        PolitikaKimligi.P5,
        Dfa.kur(listOf("OUT", "IN", COP), baslangic = "OUT", kabul = setOf("OUT")) { q, a ->
            when (q) {
                "OUT" -> if (a == LOGIN) "IN" else COP
                "IN" -> if (a == LOGOUT) "OUT" else "IN"
                else -> COP
            }
        },
        "( login [^logout]* logout )*"
    )

    val tumu: List<Politika> = listOf(p1, p2, p3, p4, p5)

    fun bul(kimlik: PolitikaKimligi): Politika = tumu.first { it.kimlik == kimlik }
}
