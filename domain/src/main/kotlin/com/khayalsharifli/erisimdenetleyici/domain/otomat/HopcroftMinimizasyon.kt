package com.khayalsharifli.erisimdenetleyici.domain.otomat

import com.khayalsharifli.erisimdenetleyici.domain.model.Olay

/**
 * Hopcroft (1971) bölüntü iyileştirme algoritması — O(|Σ|·n·log n).
 *
 * 1. Ulaşılamayan durumlar atılır.
 * 2. Başlangıç bölüntüsü {F, Q − F}.
 * 3. İş listesindeki her (bölücü sınıf, simge) çifti için, o simgeyle bölücüye giden
 *    durumlar kümesi X hesaplanır; X ile kesişen ama X'in dışına da taşan her sınıf Y
 *    ikiye bölünür. "Küçük yarıyı işle" kuralı: bölünen sınıfın küçük parçası iş listesine
 *    eklenir (büyük parça yalnızca zaten listede ise).
 * 4. Myhill–Nerode gereği sonuçtaki her sınıf tek bir durum olur; sonuç minimum DFA'dır.
 */
object HopcroftMinimizasyon {

    fun minimize(girdi: Dfa): Dfa {
        val m = girdi.kirp()
        val n = m.durumSayisi
        val k = Olay.boyut

        // Ters geçişler: ters[t][a] = { q | δ(q, a) = t }
        val ters = Array(n) { Array(k) { ArrayList<Int>(2) } }
        for (q in 0 until n) for (a in 0 until k) ters[m.gecis[q][a]][a].add(q)

        val siniflar = ArrayList<HashSet<Int>>()
        val sinifOf = IntArray(n)
        val kabulKumesi = HashSet<Int>(); val redKumesi = HashSet<Int>()
        for (q in 0 until n) if (m.kabul[q]) kabulKumesi.add(q) else redKumesi.add(q)
        if (kabulKumesi.isNotEmpty()) siniflar.add(kabulKumesi)
        if (redKumesi.isNotEmpty()) siniflar.add(redKumesi)
        siniflar.forEachIndexed { i, s -> for (q in s) sinifOf[q] = i }

        val isListesi = ArrayDeque<Pair<Int, Int>>()         // (sınıf indeksi, simge)
        val listede = HashSet<Pair<Int, Int>>()
        fun ekle(sinif: Int, a: Int) { val c = sinif to a; if (listede.add(c)) isListesi.add(c) }

        val kucukBaslangic = if (siniflar.size == 1 || siniflar[0].size <= siniflar[1].size) 0 else 1
        for (a in 0 until k) ekle(kucukBaslangic, a)

        while (isListesi.isNotEmpty()) {
            val (bolucu, a) = isListesi.removeFirst(); listede.remove(bolucu to a)

            // X = { q | δ(q, a) ∈ bölücü }
            val x = HashSet<Int>()
            for (t in siniflar[bolucu]) x.addAll(ters[t][a])
            if (x.isEmpty()) continue

            // X'in dokunduğu sınıfları ve her birinin X ile kesişimini grupla
            val kesisimler = HashMap<Int, HashSet<Int>>()
            for (q in x) kesisimler.getOrPut(sinifOf[q]) { HashSet() }.add(q)

            for ((c, kesisim) in kesisimler) {
                val y = siniflar[c]
                if (kesisim.size == y.size) continue        // Y ⊆ X: bölünme yok
                // Y → (Y ∩ X), (Y − X)
                y.removeAll(kesisim)
                val yeniIndeks = siniflar.size
                siniflar.add(kesisim)
                for (q in kesisim) sinifOf[q] = yeniIndeks
                val kucuk = if (kesisim.size <= y.size) yeniIndeks else c
                for (b in 0 until k) {
                    if (listede.contains(c to b)) ekle(yeniIndeks, b)   // ikisi de listede olsun
                    else ekle(kucuk, b)                                 // yalnızca küçük yarı
                }
            }
        }

        // Bölüm otomatı: her sınıf bir durum
        val temsilci = IntArray(siniflar.size) { siniflar[it].minOrNull()!! }
        val adlar = siniflar.indices.map { c -> m.durumAdlari[temsilci[c]] }
        val kabul = BooleanArray(siniflar.size) { c -> m.kabul[temsilci[c]] }
        val gecis = Array(siniflar.size) { c -> IntArray(k) { a -> sinifOf[m.gecis[temsilci[c]][a]] } }
        return Dfa(adlar, sinifOf[m.baslangic], kabul, gecis)
    }
}
