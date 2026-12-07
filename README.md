<div align="center">

# 🔐 Otomat Tabanlı Erişim Denetleyici

**Mobil bankacılık kimlik doğrulama akışlarında erişim kontrolü politikalarının sonlu otomatlarla çalışma zamanında doğrulanması**

*Hesaplama Teorisi — Doktora Programı, Bilgisayar Mühendisliği — Proje Çalışması*
*Hazırlayan: Khayal Sharifli*

![Kotlin](https://img.shields.io/badge/Kotlin-2.0-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=android&logoColor=white)
![Mimari](https://img.shields.io/badge/Mimari-Clean%20Architecture-1F4E79)
![Backend](https://img.shields.io/badge/Backend-yok%20%7C%20tamamen%20yerel-3C6E71)
![Testler](https://img.shields.io/badge/Birim%20testleri-JUnit%204-1B8A4C)

</div>

---

## 📌 Proje nedir?

Bir mobil bankacılık uygulamasında kullanıcı, hassas verilere (bakiye, kart bilgisi, para transferi) yalnızca belirli
bir **olay sırası** gerçekleştikten sonra erişebilmelidir: giriş → OTP doğrulaması → yetkilendirme → işlem, zaman aşımında
yeniden giriş, üç başarısız OTP'den sonra kilit… Uygulama pratiğinde bu kurallar koda dağılmış `if / else` ifadeleriyle
uygulanır ve hatalı bir sıra fark edilmeden üretime çıkabilir.

Bu projede güvenlik olayları bir **alfabe Σ**, her kullanıcı oturumu bu alfabe üzerinde bir **dizgi (iz)**, güvenli
oturumların kümesi ise bir **düzgün dil** olarak ele alınır. Her politika bir **DFA** (ve eşdeğer bir düzgün ifade) ile
tanımlanır, beş politika **çarpım otomatı** ile tek bir denetleyicide birleştirilir, **Hopcroft** algoritmasıyla minimize
edilir ve uygulama her olayda yalnızca **bir tablo okuması** ile oturumun politikaya uyup uymadığına karar verir.

Bu depo, araştırma raporunda tanımlanan modelin **Kotlin / Jetpack Compose ile yazılmış, tamamen yerel çalışan
Android uygulamasını** içerir. Backend yoktur; bütün mantık cihaz üzerinde çalışır.

---

## 🧭 Araştırma soruları ve uygulamadaki karşılığı

| # | Araştırma sorusu | Uygulamada nerede? |
|---|---|---|
| **AS1** | Erişim politikaları düzgün ifade / DFA ile temsil edilebilir mi? | `PolitikaTanimlari` (5 DFA + 5 düzgün ifade), `DuzgunIfadeDenkligiUseCase` (düzgün ifade → Thompson ε-NFA → altküme DFA → Hopcroft → elle tasarlanan DFA ile denklik sınaması) |
| **AS2** | İhlaller çalışma zamanında nasıl tespit edilir, ek yük nedir? | `OturumDenetleyicisi` (olay başına O(1), üç değerli karar), `GecikmeOlcUseCase` (cihaz üstü ns/olay ölçümü) |
| **AS3** | Politikalar çarpım otomatı ile birleştirilebilir mi, durum karmaşıklığı nasıl büyür? | `BirlesikOtomat`, `CarpimOtomati`, `HopcroftMinimizasyon`, `BilesimRaporuUseCase` |

---

## 🏛️ Mimari — Clean Architecture

Proje üç katmana (modüle) ayrılmıştır. **Bütün iş mantığı — her `if`, `else`, `when` — `:domain` modülündeki use case'lerde
ve otomat tanımlarında yaşar.** ViewModel'ler yalnızca use case çağırır ve sonucu `UiState`'e yazar; Compose ekranları
yalnızca `UiState`'i çizer.

![Mimari](docs/mimari.png)

```
OtomatErisimDenetleyici/
├── domain/        ← saf Kotlin (JVM), Android bağımlılığı YOK
│   └── src/main/kotlin/.../domain/
│       ├── model/        Olay (Σ), Karar (⊤ / ? / ⊥), Tepki, PolitikaKimligi, DenetimAdimi …
│       ├── otomat/       Dfa, CarpimOtomati, HopcroftMinimizasyon, DuzgunIfade (Thompson + altküme yapısı)
│       ├── politika/     PolitikaTanimlari (P1…P5), BirlesikOtomat, OturumDenetleyicisi
│       └── usecase/      OlayIsle, OturumuSifirla, GuvenliOlaylariHesapla, IzDenetle, OrnekIzleriGetir,
│                         PolitikaOzetleriniGetir, BilesimRaporu, DuzgunIfadeDenkligi, GecikmeOlc
│   └── src/test/         DomainTest — raporun Tablo 4 / 6 / 8 sonuçlarını yeniden üretir
├── presentation/  ← ViewModel + UiState (SimulatorViewModel, IzAnalizViewModel, OtomatViewModel)
├── ui/            ← Jetpack Compose ekranları, tema, ortak bileşenler, alt gezinti
├── app/           ← MainActivity, UygulamaKonteyneri (elle bağımlılık enjeksiyonu), manifest
└── docs/          ← şekiller (DFA çizimleri, birleşik otomat, mimari)
```

### Kullanılan desenler

| Desen | Nerede / neden |
|---|---|
| **Clean Architecture (domain / presentation / ui)** | Bağımlılık yönü tek taraflıdır: `ui → presentation → domain`. `domain` hiçbir Android sınıfı görmez; bu sayede otomat mantığı JVM'de cihazsız test edilir. |
| **Use Case (Interactor)** | Her kullanıcı eylemi tek bir sınıftır (`OlayIsleUseCase`, `IzDenetleUseCase` …). Karar mantığı başka hiçbir katmanda tekrarlanmaz. |
| **MVVM + tek yönlü veri akışı (UDF)** | ViewModel bir `StateFlow<UiState>` yayar; ekran yalnızca bu durumu çizer ve olayları ViewModel'e geri iletir. |
| **Immutable UiState** | `data class` + `copy` ile durum güncellenir; yarış durumu ve tutarsız ekran oluşmaz. |
| **Elle bağımlılık enjeksiyonu** | `UygulamaKonteyneri` use case'leri bir kez kurar ve `ViewModelProvider.Factory` ile ViewModel'lere verir (Hilt/Koin gerekmedi). |
| **Tek doğruluk kaynağı** | Politikalar yalnızca `PolitikaTanimlari`'nda tanımlıdır; uygulamanın geri kalanı yalnızca δ'yı uygular. |

---

## 📱 Ekranlar

![Ekranlar](docs/ekranlar.png)

| Simülatör | İz Analizi | Otomatlar |
|---|---|---|
| Olay düğmelerine basarak canlı bir oturum oluşturulur. Beş politika DFA'sı ve minimize birleşik otomat eş zamanlı ilerler; karar (KABUL / BEKLEMEDE / İHLAL), ihlal eden politika, konum ve düzeltici tepki anında gösterilir. Mevcut durumda ihlal üretecek olaylar kırmızı işaretlenir. | Bir olay günlüğü yapıştırılır veya örnek izlerden biri seçilir; her adım için beş otomatın durumu ve birleşik karar tablo hâlinde listelenir. | Politikaların DFA özetleri ve düzgün ifadeleri; düzgün ifade → NFA → DFA → minimum DFA zinciri ve denklik sonuçları; çarpım otomatının büyümesi ve Hopcroft'un etkisi; cihaz üstünde olay başına gecikme ölçümü. |

---

## 🔤 Olay alfabesi Σ

```
Σ = { login, otp_send, otp_ok, otp_fail, authorize, access_data, transfer, timeout, lock, logout }
```

| Olay | Anlamı |
|---|---|
| `login` | Kullanıcı adı/şifre veya biyometri ile birinci faktör girişi |
| `otp_send` | Tek kullanımlık şifrenin (SMS/push) gönderilmesi |
| `otp_ok` / `otp_fail` | OTP'nin doğru / yanlış girilmesi |
| `authorize` | Bir işlem için ek yetkilendirme (limit onayı, PIN) |
| `access_data` | Hassas veriye erişim (bakiye, kart bilgisi) |
| `transfer` | Para transferi |
| `timeout` | Oturum zaman aşımı |
| `lock` | Hesabın kilitlenmesi |
| `logout` | Oturumun kapatılması |

---

## 📜 Politikalar

| Politika | Tanım | Tür | \|Q\| (çöp dahil) | İhlalde tepki |
|---|---|---|---|---|
| **P1** | `access_data` veya `transfer`, aynı kimlik doğrulama penceresinde daha önce bir `otp_ok` olmadan gerçekleşemez; `timeout`, `logout`, `lock` pencereyi kapatır. | Güvenlik | 3 | `REQUIRE_REAUTH` |
| **P2** | Üçüncü ardışık `otp_fail`'den sonraki olay zorunlu olarak `lock` olmalıdır; kilitli hesapta yalnızca `logout`'a izin verilir; `otp_ok` sayacı sıfırlar. | Güvenlik | 6 | `LOCK_ACCOUNT` |
| **P3** | `timeout`'tan sonra `login` (veya `logout`) gelmeden başka hiçbir olaya izin verilmez. | Güvenlik | 3 | `REQUIRE_REAUTH` |
| **P4** | `transfer`, aynı pencerede daha önce bir `authorize` olmadan gerçekleşemez. | Güvenlik | 3 | `SUPPRESS_EVENT` |
| **P5** | İz, `(login … logout)` bloklarının art arda bağlanmasından oluşmalıdır. | Oturum bütünlüğü | 3 | `TERMINATE` |

<details>
<summary><b>DFA çizimleri</b> (çöp durumu ⊥ ve ona giden geçişler gizlenmiştir; gösterilmeyen her geçiş ⊥'ye gider)</summary>

| P1 — Hassas erişimden önce OTP | P3 — Zaman aşımından sonra yeniden giriş |
|---|---|
| ![P1](docs/sekil1_P1_otp.png) | ![P3](docs/sekil3_P3_zaman_asimi.png) |

| P4 — Transferden önce yetkilendirme | P5 — Oturum bütünlüğü |
|---|---|
| ![P4](docs/sekil4_P4_yetkilendirme.png) | ![P5](docs/sekil5_P5_oturum.png) |

P2 — Üç başarısız OTP sonrası kilit

![P2](docs/sekil2_P2_kilit.png)

</details>

### Düzgün ifadeler

Uygulama içindeki düzgün ifade söz dizimi: `|` birleşim, boşluk zincirleme, `* + ?`, `( )`, `[a b]` simge sınıfı, `[^a b]` tamamlayan sınıf, `eps` boş dizgi.

```
P1:  ( [^otp_ok access_data transfer] | otp_ok [^timeout logout lock]* [timeout logout lock] )*  ( otp_ok [^timeout logout lock]* )?
P3:  ( [^timeout] | timeout timeout* ( login | logout ) )*  timeout*
P4:  ( [^authorize transfer] | authorize [^timeout logout lock]* [timeout logout lock] )*  ( authorize [^timeout logout lock]* )?
P5:  ( login [^logout]* logout )*
P2:  bkz. PolitikaTanimlari.kt (sayaç sınırlı olduğu için açık biçimde yazılmıştır)
```

Beş ifadenin tamamı, Thompson → altküme yapısı → Hopcroft zincirinden geçirilip elle tasarlanan DFA ile
**denklik sınamasından** (çarpım otomatı + kabul tutarlılığı) geçirilir; sonuç uygulamanın *Otomatlar* ekranında ve
`DomainTest`'te görülebilir.

---

## ⚙️ Çalışma zamanı denetleyicisi

```
                    ┌──────────────── her olayda tek bir δ uygulaması ────────────────┐
  olay  ──────────▶ │  q ← δ(q, olay)                                                 │
                    │  ölü durum  → İHLAL  (⊥)   ihlal eden politika + düzeltici tepki │
                    │  kabul      → KABUL  (⊤)   oturum tamamlandı                     │
                    │  aksi hâlde → BEKLEMEDE (?) oturum devam ediyor                  │
                    └─────────────────────────────────────────────────────────────────┘
```

* **Güvenlik otomatı** (Schneider, 2000): kaçışsız (ölü) duruma geçiş kalıcı ihlaldir.
* **Üç değerli karar** (Bauer, Leucker ve Schallhart, 2011): sonlu ön ekler için ⊤ / ⊥ / ?.
* **Düzeltici tepki** (Ligatti, Bauer ve Walker, 2005 — *edit automata*): yeniden kimlik doğrulama isteme (olay ekleme), olayı bastırma, kilitleme, sonlandırma.
* Çalışma anı belleği yalnızca birkaç tamsayıdır (5 ayrı DFA durumu + 1 birleşik durum); iz saklanmaz → **O(1)** bellek, **O(1)** olay başına süre.

---

## 📊 Sonuçlar (uygulama tarafından yeniden üretilir)

**Çarpım otomatının büyümesi ve minimizasyon** — `BilesimRaporuUseCase`

| Bileşim | Üst sınır ∏\|Qᵢ\| | Ulaşılabilir | Hopcroft sonrası | Azalma |
|---|---:|---:|---:|---:|
| P1 | 3 | 3 | 3 | — |
| P1×P2 | 18 | 17 | 9 | %47 |
| P1×P2×P3 | 54 | 42 | 12 | %71 |
| P1×P2×P3×P4 | 162 | 114 | 18 | %84 |
| **P1×P2×P3×P4×P5** | **486** | **268** | **22** | **%92** |

Minimize birleşik otomat (21 canlı durum + ⊥):

![Birleşik otomat](docs/sekil6_birlesik_otomat.png)

**Düzgün ifade → NFA → DFA → minimum DFA** — `DuzgunIfadeDenkligiUseCase`

| Politika | Thompson NFA | Altküme DFA | Hopcroft sonrası | Elle DFA | Denk mi? |
|---|---:|---:|---:|---:|---|
| P1 | 22 | 6 | 3 | 3 | Evet |
| P2 | 122 | 13 | 6 | 6 | Evet |
| P3 | 22 | 7 | 3 | 3 | Evet |
| P4 | 22 | 6 | 3 | 3 | Evet |
| P5 | 10 | 5 | 3 | 3 | Evet |

**Örnek izler** — `IzDenetleUseCase`

| İz | Karar | İhlal (politika, konum, tepki) |
|---|---|---|
| `login otp_send otp_ok authorize access_data logout` | ACCEPTING | — |
| `login access_data logout` | VIOLATION | P1, 1 (`access_data`), REQUIRE_REAUTH |
| `login otp_send otp_fail otp_send otp_fail otp_send otp_fail lock logout` | ACCEPTING | — |
| `login otp_send otp_ok timeout access_data logout` | VIOLATION | P1, 4 (`access_data`), REQUIRE_REAUTH |
| `login otp_send otp_ok transfer logout` | VIOLATION | P4, 3 (`transfer`), SUPPRESS_EVENT |
| `login otp_send otp_ok authorize transfer transfer logout` | ACCEPTING | — |

Olay başına gecikme, uygulamanın *Otomatlar* ekranındaki **"Gecikmeyi ölç"** düğmesiyle doğrudan cihaz üzerinde ölçülür
(ayrı DFA'lar: 5 tablo okuması; minimize çarpım DFA: 1 tablo okuması).

---

## 🚀 Kurulum ve çalıştırma

**Gereksinimler:** Android Studio Ladybug (2024.2) veya üzeri, JDK 17+, Android SDK 35.

```bash
git clone <depo-adresi>
cd OtomatErisimDenetleyici
```

1. Android Studio → **Open** → proje klasörünü seçin; Gradle senkronizasyonunu bekleyin
   (Gradle wrapper eksikse Android Studio oluşturmayı önerir; ya da `gradle wrapper` komutunu çalıştırın).
2. Bir emülatör veya cihaz seçip **Run ▶** ile `app` yapılandırmasını çalıştırın.

**Birim testleri** (cihaz gerektirmez; raporun Tablo 4 / 6 / 8 sonuçlarını doğrular):

```bash
./gradlew :domain:test
```

---

## 🧩 Kod örnekleri

**Çarpım otomatı** — yalnızca ulaşılabilir çiftler (`CarpimOtomati.kt`)

```kotlin
fun carpim(m1: Dfa, m2: Dfa, islem: Islem = Islem.KESISIM): Dfa {
    val indeks = HashMap<Long, Int>(); val ciftler = ArrayList<Long>()
    fun kimlik(p: Int, q: Int) = indeks.getOrPut(p.toLong() * m2.durumSayisi + q) { ciftler.add(...); ciftler.size - 1 }
    kimlik(m1.baslangic, m2.baslangic)
    var i = 0
    while (i < ciftler.size) {                       // genişlik öncelikli keşif
        val (p, q) = ciftler[i].ayir()
        gecisler += IntArray(Olay.boyut) { a -> kimlik(m1.gecis[p][a], m2.gecis[q][a]) }
        i++
    }
    // F = F₁ × F₂ (kesişim)  veya  F₁×Q₂ ∪ Q₁×F₂ (birleşim)
}
```

**Üç değerli karar** (`OturumDenetleyicisi.kt`)

```kotlin
private fun karar(dfa: Dfa, durum: Int): Karar = when {
    dfa.oluMu(durum) -> Karar.IHLAL      // ⊥ : kaçışsız durum, kalıcı ihlal
    dfa.kabul[durum] -> Karar.KABUL      // ⊤ : oturum tamamlandı
    else             -> Karar.BEKLEMEDE  // ? : oturum devam ediyor
}
```

**ViewModel yalnızca use case çağırır** (`SimulatorViewModel.kt`)

```kotlin
fun olayGonder(olay: Olay) {
    val g = olayIsle(olay)                       // iş mantığı domain'de
    _state.value = SimulatorUiState(gorunum = g, iz = _state.value.iz + olay,
                                    ihlalUretenOlaylar = guvenliOlaylar(g))
}
```

---

## 📚 Kuramsal dayanak

* Alpern, B. ve Schneider, F. B. (1985). Defining liveness. *Information Processing Letters*, 21(4).
* Schneider, F. B. (2000). Enforceable security policies. *ACM TISSEC*, 3(1).
* Ligatti, J., Bauer, L. ve Walker, D. (2005). Edit automata. *Int. J. Inf. Security*, 4(1–2).
* Bauer, A., Leucker, M. ve Schallhart, C. (2011). Runtime verification for LTL and TLTL. *ACM TOSEM*, 20(4).
* Rabin, M. O. ve Scott, D. (1959). Finite automata and their decision problems. *IBM J. R&D*, 3(2).
* Thompson, K. (1968). Regular expression search algorithm. *CACM*, 11(6).
* Hopcroft, J. E. (1971). An n log n algorithm for minimizing states in a finite automaton.
* Yu, S. (2001). State complexity of regular languages. *J. Automata, Languages and Combinatorics*, 6(2).
* Hopcroft, Motwani ve Ullman (2006); Sipser (2013).

Ayrıntılı literatür taraması, biçimsel model ve değerlendirme için proje **Final Raporu**'na bakınız.

---

<div align="center">
<sub>Bu depo, Hesaplama Teorisi dersi proje çalışması kapsamında hazırlanmıştır. Gerçek müşteri verisi kullanılmamıştır; olay adları jeneriktir.</sub>
</div>
