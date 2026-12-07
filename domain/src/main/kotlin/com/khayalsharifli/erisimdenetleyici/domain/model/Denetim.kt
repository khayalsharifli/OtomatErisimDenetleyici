package com.khayalsharifli.erisimdenetleyici.domain.model

/**
 * Sonlu izler için üç değerli karar (Bauer, Leucker ve Schallhart, 2011):
 *  - KABUL     (⊤): iz şu ana kadar politikayı sağlıyor ve kabul durumunda (oturum tamamlandı)
 *  - BEKLEMEDE (?): henüz ihlal yok, ancak kabul durumunda da değil (oturum devam ediyor)
 *  - IHLAL     (⊥): kaçışsız (ölü) duruma girildi; hiçbir devam izi kabul edilemez
 */
enum class Karar(val etiket: String) {
    KABUL("ACCEPTING"),
    BEKLEMEDE("PENDING"),
    IHLAL("VIOLATION")
}

/**
 * İhlal anında önerilen düzeltici tepki — Ligatti, Bauer ve Walker (2005) "edit automata"
 * modelindeki durdurma / olay ekleme / olay bastırma fikrinden esinlenmiştir.
 */
enum class Tepki(val etiket: String, val aciklama: String) {
    YENIDEN_KIMLIK_DOGRULAMA("REQUIRE_REAUTH", "Yeniden kimlik doğrulama iste (olay ekleme)"),
    HESABI_KILITLE("LOCK_ACCOUNT", "Hesabı kilitle"),
    OLAYI_BASTIR("SUPPRESS_EVENT", "Olayı bastır, işlemi engelle (olay bastırma)"),
    OTURUMU_SONLANDIR("TERMINATE", "Oturumu sonlandır (durdurma)")
}

/** Politikanın kimliği (P1 … P5). */
enum class PolitikaKimligi(val kod: String, val baslik: String, val tanim: String, val tepki: Tepki) {
    P1(
        "P1", "Hassas erişimden önce OTP",
        "access_data veya transfer, aynı kimlik doğrulama penceresinde daha önce bir otp_ok olmadan " +
            "gerçekleşemez; timeout, logout ve lock pencereyi kapatır.",
        Tepki.YENIDEN_KIMLIK_DOGRULAMA
    ),
    P2(
        "P2", "Üç başarısız OTP sonrası kilit",
        "Üçüncü ardışık otp_fail'den sonraki olay zorunlu olarak lock olmalıdır; lock hesabı kilitler ve " +
            "kilitli hesapta yalnızca logout'a izin verilir; otp_ok sayacı sıfırlar.",
        Tepki.HESABI_KILITLE
    ),
    P3(
        "P3", "Zaman aşımından sonra yeniden giriş",
        "timeout'tan sonra login (veya oturumu kapatan logout) gelmeden başka hiçbir olaya izin verilmez.",
        Tepki.YENIDEN_KIMLIK_DOGRULAMA
    ),
    P4(
        "P4", "Transferden önce yetkilendirme",
        "transfer, aynı pencerede daha önce bir authorize olmadan gerçekleşemez; timeout, logout ve lock " +
            "yetkiyi düşürür.",
        Tepki.OLAYI_BASTIR
    ),
    P5(
        "P5", "Oturum bütünlüğü",
        "İz, (login … logout) bloklarının art arda bağlanmasından oluşmalıdır; oturum dışında login " +
            "dışında olay olamaz.",
        Tepki.OTURUMU_SONLANDIR
    )
}

/** Tek bir politikanın bir olay sonrasındaki durumu. */
data class PolitikaDurumu(
    val kimlik: PolitikaKimligi,
    val durumAdi: String,
    val karar: Karar
)

/** Tespit edilen ilk ihlalin ayrıntısı. */
data class Ihlal(
    val politika: PolitikaKimligi,
    val konum: Int,          // izdeki 0 tabanlı olay indeksi
    val olay: Olay,
    val oncekiDurum: String,
    val tepki: Tepki
)

/**
 * Bir olay işlendikten sonra denetleyicinin tam görünümü.
 * Hem ayrı DFA'ların hem de minimize birleşik otomatın kararı verilir; ikisi her zaman uyuşmalıdır.
 */
data class DenetimAdimi(
    val konum: Int,
    val olay: Olay?,                 // null: henüz olay işlenmedi (başlangıç görünümü)
    val politikaDurumlari: List<PolitikaDurumu>,
    val birlesikDurumAdi: String,
    val birlesikKarar: Karar,
    val ihlal: Ihlal?
) {
    /** Genel karar: herhangi bir politika ihlalde ise IHLAL, tümü kabulde ise KABUL, aksi hâlde BEKLEMEDE. */
    val genelKarar: Karar get() = birlesikKarar
}

/** Bütün bir izin denetim sonucu. */
data class IzDenetimSonucu(
    val iz: Iz,
    val adimlar: List<DenetimAdimi>,
    val sonKarar: Karar,
    val ilkIhlal: Ihlal?
)
