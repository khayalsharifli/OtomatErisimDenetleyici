package com.khayalsharifli.erisimdenetleyici.domain.otomat

import com.khayalsharifli.erisimdenetleyici.domain.model.Olay

/**
 * Belirlenimci sonlu otomat  M = (Q, Σ, δ, q₀, F).
 *
 * - Q      : 0 … durumSayisi-1 indeksleri; [durumAdlari] okunabilir adlar
 * - Σ      : [Olay] alfabesi (sütun indeksi = Olay.ordinal)
 * - δ      : [gecis][q][a] → durum  (tam tanımlı: her (q, a) için bir hedef var)
 * - q₀     : [baslangic]
 * - F      : [kabul][q] == true
 *
 * Çöp durumu (⊥) ayrı bir kavram olarak saklanmaz; "ölü" durumlar
 * ([oluDurumlar]) kabul durumuna hiçbir dizgiyle ulaşamayan durumlar olarak hesaplanır.
 */
class Dfa(
    val durumAdlari: List<String>,
    val baslangic: Int,
    val kabul: BooleanArray,
    val gecis: Array<IntArray>
) {
    val durumSayisi: Int get() = durumAdlari.size

    init {
        require(kabul.size == durumSayisi) { "kabul dizisi Q ile aynı boyutta olmalı" }
        require(gecis.size == durumSayisi) { "geçiş tablosu Q ile aynı boyutta olmalı" }
        require(gecis.all { it.size == Olay.boyut }) { "her durum için |Σ| geçiş tanımlanmalı" }
    }

    /** δ(q, a) */
    fun adim(durum: Int, olay: Olay): Int = gecis[durum][olay.ordinal]

    /** δ*(q₀, w) — izin tamamını okur ve son durumu döner. */
    fun calistir(iz: List<Olay>): Int = iz.fold(baslangic) { q, a -> adim(q, a) }

    /** w ∈ L(M) ? */
    fun kabulEder(iz: List<Olay>): Boolean = kabul[calistir(iz)]

    /**
     * Ölü durumlar: kendisinden hiçbir kabul durumuna ulaşılamayan durumlar.
     * Güvenlik özelliklerinde bu küme tek bir denklik sınıfıdır (çöp durumu ⊥);
     * bir ölü duruma geçiş kalıcı ihlal anlamına gelir (Schneider, 2000).
     */
    val oluDurumlar: BooleanArray by lazy {
        // Ters grafta kabul durumlarından geriye doğru erişilebilirlik
        val ters = Array(durumSayisi) { mutableListOf<Int>() }
        for (q in 0 until durumSayisi) for (a in 0 until Olay.boyut) ters[gecis[q][a]].add(q)
        val canli = BooleanArray(durumSayisi)
        val kuyruk = ArrayDeque<Int>()
        for (q in 0 until durumSayisi) if (kabul[q]) { canli[q] = true; kuyruk.add(q) }
        while (kuyruk.isNotEmpty()) {
            val q = kuyruk.removeFirst()
            for (p in ters[q]) if (!canli[p]) { canli[p] = true; kuyruk.add(p) }
        }
        BooleanArray(durumSayisi) { !canli[it] }
    }

    fun oluMu(durum: Int): Boolean = oluDurumlar[durum]

    /** Başlangıçtan ulaşılabilen durumlar (BFS). */
    fun ulasilabilirDurumlar(): List<Int> {
        val gorulen = BooleanArray(durumSayisi)
        val sira = ArrayList<Int>()
        val kuyruk = ArrayDeque<Int>()
        gorulen[baslangic] = true; kuyruk.add(baslangic)
        while (kuyruk.isNotEmpty()) {
            val q = kuyruk.removeFirst(); sira.add(q)
            for (a in 0 until Olay.boyut) {
                val t = gecis[q][a]
                if (!gorulen[t]) { gorulen[t] = true; kuyruk.add(t) }
            }
        }
        return sira
    }

    /** Ulaşılamayan durumları atar (minimizasyon öncesi ön işlem). */
    fun kirp(): Dfa {
        val ulasilan = ulasilabilirDurumlar()
        if (ulasilan.size == durumSayisi) return this
        val yeniIndeks = IntArray(durumSayisi) { -1 }
        ulasilan.forEachIndexed { i, q -> yeniIndeks[q] = i }
        return Dfa(
            durumAdlari = ulasilan.map { durumAdlari[it] },
            baslangic = yeniIndeks[baslangic],
            kabul = BooleanArray(ulasilan.size) { kabul[ulasilan[it]] },
            gecis = Array(ulasilan.size) { i -> IntArray(Olay.boyut) { a -> yeniIndeks[gecis[ulasilan[i]][a]] } }
        )
    }

    /** Tamamlayan otomat: kabul durumları ters çevrilir (δ tam tanımlı olduğu için yeterlidir). */
    fun tamamlayan(): Dfa = Dfa(durumAdlari, baslangic, BooleanArray(durumSayisi) { !kabul[it] }, gecis)

    /** Geçiş tablosunun bellek maliyeti (bayt): |Q|·|Σ|·4 + |Q|. */
    val tabloBellegiBayt: Int get() = durumSayisi * Olay.boyut * 4 + durumSayisi

    /** Graphviz DOT çıktısı (ölü durumlar ve onlara giden geçişler okunabilirlik için gizlenir). */
    fun dot(baslik: String = "DFA", oluGizle: Boolean = true): String = buildString {
        appendLine("digraph \"$baslik\" {")
        appendLine("  rankdir=LR; node [shape=circle, fontname=\"Helvetica\"];")
        appendLine("  __start [shape=point];")
        appendLine("  __start -> q$baslangic;")
        for (q in 0 until durumSayisi) {
            if (oluGizle && oluMu(q)) continue
            val sekil = if (kabul[q]) "doublecircle" else "circle"
            appendLine("  q$q [label=\"${durumAdlari[q]}\", shape=$sekil];")
        }
        for (q in 0 until durumSayisi) {
            if (oluGizle && oluMu(q)) continue
            val hedefeGore = HashMap<Int, MutableList<String>>()
            for (a in Olay.entries) {
                val t = gecis[q][a.ordinal]
                if (oluGizle && oluMu(t)) continue
                hedefeGore.getOrPut(t) { mutableListOf() }.add(a.etiket)
            }
            for ((t, etiketler) in hedefeGore) appendLine("  q$q -> q$t [label=\"${etiketler.joinToString("\\n")}\"];")
        }
        appendLine("}")
    }

    companion object {
        /**
         * Geçiş fonksiyonunu lambda ile tanımlayarak DFA kurar. Adlar listesindeki indeksler Q'dur.
         * [delta] (durumAdı, olay) → hedefDurumAdı
         */
        fun kur(
            adlar: List<String>,
            baslangic: String,
            kabul: Set<String>,
            delta: (String, Olay) -> String
        ): Dfa {
            val indeks = adlar.withIndex().associate { (i, ad) -> ad to i }
            return Dfa(
                durumAdlari = adlar,
                baslangic = indeks.getValue(baslangic),
                kabul = BooleanArray(adlar.size) { adlar[it] in kabul },
                gecis = Array(adlar.size) { q ->
                    IntArray(Olay.boyut) { a ->
                        val hedef = delta(adlar[q], Olay.entries[a])
                        indeks[hedef] ?: error("Tanımsız durum: $hedef")
                    }
                }
            )
        }
    }
}
