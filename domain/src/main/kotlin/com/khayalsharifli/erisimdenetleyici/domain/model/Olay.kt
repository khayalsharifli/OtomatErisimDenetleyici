package com.khayalsharifli.erisimdenetleyici.domain.model

/**
 * Güvenlik olay alfabesi Σ.
 *
 * Her kullanıcı oturumu bu alfabe üzerinde bir dizgidir (iz, trace).
 * Enum sırası, DFA geçiş tablolarındaki sütun indeksidir ([ordinal]).
 */
enum class Olay(val etiket: String, val aciklama: String) {
    LOGIN("login", "Kullanıcı adı/şifre veya biyometri ile birinci faktör girişi"),
    OTP_SEND("otp_send", "Tek kullanımlık şifrenin (SMS/push) gönderilmesi"),
    OTP_OK("otp_ok", "OTP'nin doğru girilmesi (ikinci faktör başarılı)"),
    OTP_FAIL("otp_fail", "OTP'nin yanlış girilmesi"),
    AUTHORIZE("authorize", "Bir işlem için ek yetkilendirme (işlem limiti onayı, PIN)"),
    ACCESS_DATA("access_data", "Hassas veriye (bakiye, kart bilgisi) erişim"),
    TRANSFER("transfer", "Para transferi"),
    TIMEOUT("timeout", "Oturum zaman aşımı (hareketsizlik)"),
    LOCK("lock", "Hesabın kilitlenmesi"),
    LOGOUT("logout", "Oturumun kapatılması");

    companion object {
        /** |Σ| */
        val boyut: Int get() = entries.size

        /** Kimlik doğrulama penceresini kapatan olaylar: R = {timeout, logout, lock}. */
        val sifirlayanlar: Set<Olay> = setOf(TIMEOUT, LOGOUT, LOCK)

        fun etiketten(etiket: String): Olay? = entries.firstOrNull { it.etiket == etiket.trim() }
    }
}

/** Σ* üzerinde bir dizgi: kullanıcı oturumunun olay izi. */
typealias Iz = List<Olay>

/** "login otp_send otp_ok ..." biçimindeki metni ize çevirir; bilinmeyen simge varsa null döner. */
fun String.izeCevir(): Iz? {
    val parcalar = trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    val olaylar = parcalar.map { Olay.etiketten(it) ?: return null }
    return olaylar
}

fun Iz.metne(): String = joinToString(" ") { it.etiket }
