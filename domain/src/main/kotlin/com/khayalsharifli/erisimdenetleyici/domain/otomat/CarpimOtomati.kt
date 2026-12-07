package com.khayalsharifli.erisimdenetleyici.domain.otomat

import com.khayalsharifli.erisimdenetleyici.domain.model.Olay

/**
 * Çarpım otomatı  M₁ × M₂ = (Q₁ × Q₂, Σ, δ, (p₀, q₀), F)
 *   δ((p, q), a) = (δ₁(p, a), δ₂(q, a))
 *
 * - Kesişim için  F = F₁ × F₂            →  L = L(M₁) ∩ L(M₂)
 * - Birleşim için F = F₁×Q₂ ∪ Q₁×F₂      →  L = L(M₁) ∪ L(M₂)
 *
 * Yalnızca başlangıç çiftinden ulaşılabilen çiftler üretilir (genişlik öncelikli keşif);
 * bu yüzden durum sayısı kuramsal üst sınır |Q₁|·|Q₂| (Yu, 2001) altında kalabilir.
 */
object CarpimOtomati {

    enum class Islem { KESISIM, BIRLESIM }

    fun carpim(m1: Dfa, m2: Dfa, islem: Islem = Islem.KESISIM): Dfa {
        val indeks = HashMap<Long, Int>()
        val ciftler = ArrayList<Long>()
        val m2Boyut = m2.durumSayisi.toLong()

        fun kimlik(p: Int, q: Int): Int {
            val anahtar = p.toLong() * m2Boyut + q
            return indeks.getOrPut(anahtar) { ciftler.add(anahtar); ciftler.size - 1 }
        }

        kimlik(m1.baslangic, m2.baslangic)
        val gecisler = ArrayList<IntArray>()
        var i = 0
        while (i < ciftler.size) {                         // genişlik öncelikli keşif
            val p = (ciftler[i] / m2Boyut).toInt()
            val q = (ciftler[i] % m2Boyut).toInt()
            val satir = IntArray(Olay.boyut) { a -> kimlik(m1.gecis[p][a], m2.gecis[q][a]) }
            gecisler.add(satir)
            i++
        }

        val adlar = ciftler.map { c ->
            val p = (c / m2Boyut).toInt(); val q = (c % m2Boyut).toInt()
            "${m1.durumAdlari[p]},${m2.durumAdlari[q]}"
        }
        val kabul = BooleanArray(ciftler.size) { k ->
            val p = (ciftler[k] / m2Boyut).toInt(); val q = (ciftler[k] % m2Boyut).toInt()
            when (islem) {
                Islem.KESISIM -> m1.kabul[p] && m2.kabul[q]
                Islem.BIRLESIM -> m1.kabul[p] || m2.kabul[q]
            }
        }
        return Dfa(adlar, 0, kabul, gecisler.toTypedArray())
    }

    /** L(M₁) ∩ … ∩ L(Mₙ) — soldan sağa artımlı çarpım. */
    fun kesisim(otomatlar: List<Dfa>): Dfa =
        otomatlar.reduce { birikim, sonraki -> carpim(birikim, sonraki, Islem.KESISIM) }

    /**
     * Denklik sınaması: L(A) = L(B) ⇔ çarpım otomatında ulaşılabilen her (p, q) çifti için
     * p ∈ F_A ⇔ q ∈ F_B. Bu, L(A) ∩ L(B̄) = ∅ ve L(Ā) ∩ L(B) = ∅ koşullarının
     * (boşluk sınaması) tek bir geçişte kontrol edilmesine eşdeğerdir.
     */
    fun denkMi(a: Dfa, b: Dfa): Boolean {
        val m2Boyut = b.durumSayisi.toLong()
        val gorulen = HashSet<Long>()
        val kuyruk = ArrayDeque<Long>()
        val baslangic = a.baslangic.toLong() * m2Boyut + b.baslangic
        gorulen.add(baslangic); kuyruk.add(baslangic)
        while (kuyruk.isNotEmpty()) {
            val c = kuyruk.removeFirst()
            val p = (c / m2Boyut).toInt(); val q = (c % m2Boyut).toInt()
            if (a.kabul[p] != b.kabul[q]) return false      // ayırt edici dizgi bulundu
            for (s in 0 until Olay.boyut) {
                val t = a.gecis[p][s].toLong() * m2Boyut + b.gecis[q][s]
                if (gorulen.add(t)) kuyruk.add(t)
            }
        }
        return true
    }
}
