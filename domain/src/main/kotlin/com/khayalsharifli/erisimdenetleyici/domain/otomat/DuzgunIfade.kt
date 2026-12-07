package com.khayalsharifli.erisimdenetleyici.domain.otomat

import com.khayalsharifli.erisimdenetleyici.domain.model.Olay

/**
 * Düzgün ifade → ε-NFA (Thompson, 1968) → DFA (altküme yapısı; Rabin ve Scott, 1959).
 *
 * Söz dizimi (simgeler Σ'daki olay etiketleridir):
 *   e | e        birleşim
 *   e e          zincirleme bağlama (boşlukla ayrılmış)
 *   e*  e+  e?   yıldız, en az bir, isteğe bağlı
 *   ( e )        gruplama
 *   [a b c]      simge sınıfı  {a, b, c}
 *   [^a b]       tamamlayan sınıf  Σ − {a, b}
 *   .            herhangi bir simge (Σ)
 *   eps          boş dizgi ε
 */
object DuzgunIfade {

    // ---------- Soyut söz dizimi ağacı ----------
    sealed interface Ifade
    data object Eps : Ifade
    data class Simge(val kume: Set<Olay>) : Ifade
    data class Bagla(val sol: Ifade, val sag: Ifade) : Ifade
    data class Birlesim(val sol: Ifade, val sag: Ifade) : Ifade
    data class Yildiz(val ic: Ifade) : Ifade
    data class ArtiBir(val ic: Ifade) : Ifade
    data class Istege(val ic: Ifade) : Ifade

    // ---------- Ayrıştırıcı (recursive descent) ----------
    fun ayristir(metin: String): Ifade = Ayristirici(belirtecle(metin)).ayristir()

    private class Ayristirici(private val belirtecler: List<String>) {
        private var konum = 0
        private fun bak(): String? = belirtecler.getOrNull(konum)
        private fun al(): String = belirtecler.getOrNull(konum++) ?: error("İfade beklenmedik şekilde bitti")

        fun ayristir(): Ifade {
            val sonuc = birlesim()
            require(konum == belirtecler.size) { "Fazla belirteç: ${bak()}" }
            return sonuc
        }

        private fun birlesim(): Ifade {
            var e = bagla()
            while (bak() == "|") { al(); e = Birlesim(e, bagla()) }
            return e
        }

        private fun bagla(): Ifade {
            var e = sonek()
            while (bak() != null && bak() != "|" && bak() != ")") e = Bagla(e, sonek())
            return e
        }

        private fun sonek(): Ifade {
            var e = atom()
            while (true) {
                e = when (bak()) {
                    "*" -> { al(); Yildiz(e) }
                    "+" -> { al(); ArtiBir(e) }
                    "?" -> { al(); Istege(e) }
                    else -> return e
                }
            }
        }

        private fun atom(): Ifade {
            val b = al()
            return when {
                b == "(" -> { val ic = birlesim(); require(al() == ")") { "')' bekleniyor" }; ic }
                b == "." -> Simge(Olay.entries.toSet())
                b == "eps" -> Eps
                b.startsWith("[^") -> Simge(Olay.entries.toSet() - kumeCoz(b.removePrefix("[^").removeSuffix("]")))
                b.startsWith("[") -> Simge(kumeCoz(b.removePrefix("[").removeSuffix("]")))
                else -> Simge(setOf(Olay.etiketten(b) ?: error("Bilinmeyen simge: $b")))
            }
        }
    }

    private fun kumeCoz(icerik: String): Set<Olay> =
        icerik.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            .map { Olay.etiketten(it) ?: error("Bilinmeyen simge: $it") }.toSet()

    private fun belirtecle(metin: String): List<String> {
        val sonuc = ArrayList<String>()
        var i = 0
        while (i < metin.length) {
            val c = metin[i]
            when {
                c.isWhitespace() -> i++
                c == '[' -> { val j = metin.indexOf(']', i); require(j > 0) { "']' eksik" }; sonuc.add(metin.substring(i, j + 1)); i = j + 1 }
                c in "()|*+?." -> { sonuc.add(c.toString()); i++ }
                else -> { val j = (i until metin.length).firstOrNull { metin[it].isWhitespace() || metin[it] in "()|*+?[]" } ?: metin.length; sonuc.add(metin.substring(i, j)); i = j }
            }
        }
        return sonuc
    }

    // ---------- ε-NFA ----------
    class Nfa(val durumSayisi: Int, val baslangic: Int, val kabul: Int,
              val gecis: List<HashMap<Int, MutableList<Int>>>,   // gecis[q][a] → hedefler
              val eps: List<MutableList<Int>>)

    /** Thompson yapısı: her alt ifade için tek giriş (s) ve tek çıkış (f) durumu. */
    fun thompson(ifade: Ifade): Nfa {
        val gecis = ArrayList<HashMap<Int, MutableList<Int>>>()
        val eps = ArrayList<MutableList<Int>>()
        fun yeni(): Int { gecis.add(HashMap()); eps.add(ArrayList()); return gecis.size - 1 }
        fun e(a: Int, b: Int) { eps[a].add(b) }

        fun kur(x: Ifade): Pair<Int, Int> = when (x) {
            is Eps -> { val s = yeni(); val f = yeni(); e(s, f); s to f }
            is Simge -> { val s = yeni(); val f = yeni(); for (o in x.kume) gecis[s].getOrPut(o.ordinal) { ArrayList() }.add(f); s to f }
            is Bagla -> { val (s1, f1) = kur(x.sol); val (s2, f2) = kur(x.sag); e(f1, s2); s1 to f2 }
            is Birlesim -> { val s = yeni(); val f = yeni(); val (s1, f1) = kur(x.sol); val (s2, f2) = kur(x.sag); e(s, s1); e(s, s2); e(f1, f); e(f2, f); s to f }
            is Yildiz -> { val s = yeni(); val f = yeni(); val (s1, f1) = kur(x.ic); e(s, s1); e(s, f); e(f1, s1); e(f1, f); s to f }
            is ArtiBir -> { val s = yeni(); val f = yeni(); val (s1, f1) = kur(x.ic); e(s, s1); e(f1, s1); e(f1, f); s to f }
            is Istege -> { val s = yeni(); val f = yeni(); val (s1, f1) = kur(x.ic); e(s, s1); e(s, f); e(f1, f); s to f }
        }
        val (s, f) = kur(ifade)
        return Nfa(gecis.size, s, f, gecis, eps)
    }

    // ---------- Altküme yapısı ----------
    fun altkumeYapisi(nfa: Nfa): Dfa {
        fun epsKapanis(kume: Set<Int>): Set<Int> {
            val sonuc = HashSet(kume); val yigin = ArrayDeque(kume)
            while (yigin.isNotEmpty()) { val q = yigin.removeLast(); for (t in nfa.eps[q]) if (sonuc.add(t)) yigin.add(t) }
            return sonuc
        }
        val indeks = HashMap<Set<Int>, Int>()
        val kumeler = ArrayList<Set<Int>>()
        fun kimlik(k: Set<Int>) = indeks.getOrPut(k) { kumeler.add(k); kumeler.size - 1 }

        kimlik(epsKapanis(setOf(nfa.baslangic)))
        val gecisler = ArrayList<IntArray>()
        var i = 0
        while (i < kumeler.size) {
            val s = kumeler[i]
            val satir = IntArray(Olay.boyut) { a ->
                val hareket = HashSet<Int>()
                for (q in s) nfa.gecis[q][a]?.let { hareket.addAll(it) }
                kimlik(epsKapanis(hareket))        // boş küme = çöp durumu
            }
            gecisler.add(satir); i++
        }
        val adlar = kumeler.indices.map { "D$it" }
        val kabul = BooleanArray(kumeler.size) { nfa.kabul in kumeler[it] }
        return Dfa(adlar, 0, kabul, gecisler.toTypedArray())
    }

    /** Tam zincir: düzgün ifade metni → minimum DFA; ara boyutlar da döndürülür. */
    data class DonusumSonucu(val nfaDurum: Int, val altkumeDfaDurum: Int, val minimumDfa: Dfa)

    fun dfaYap(metin: String): DonusumSonucu {
        val nfa = thompson(ayristir(metin))
        val ham = altkumeYapisi(nfa)
        val min = HopcroftMinimizasyon.minimize(ham)
        return DonusumSonucu(nfa.durumSayisi, ham.durumSayisi, min)
    }
}
