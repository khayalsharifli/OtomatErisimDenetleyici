package com.khayalsharifli.erisimdenetleyici

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.khayalsharifli.erisimdenetleyici.domain.politika.BirlesikOtomat
import com.khayalsharifli.erisimdenetleyici.domain.politika.OturumDenetleyicisi
import com.khayalsharifli.erisimdenetleyici.domain.politika.PolitikaTanimlari
import com.khayalsharifli.erisimdenetleyici.domain.usecase.AnlikGorunumUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.BilesimRaporuUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.DuzgunIfadeDenkligiUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.GecikmeOlcUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.GuvenliOlaylariHesaplaUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.IzDenetleUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OlayIsleUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OrnekIzleriGetirUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OturumuSifirlaUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.PolitikaOzetleriniGetirUseCase
import com.khayalsharifli.erisimdenetleyici.presentation.izanaliz.IzAnalizViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.otomat.OtomatViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.simulator.SimulatorViewModel

/**
 * Elle bağımlılık enjeksiyonu (Hilt/Koin kullanılmadı; proje küçük ve bağımlılık ağacı sığ).
 * Tüm nesneler yereldir; ağ, veritabanı veya backend yoktur.
 */
class UygulamaKonteyneri {
    // Domain çekirdeği — uygulama ömrü boyunca tek örnek
    private val politikalar = PolitikaTanimlari.tumu
    private val birlesikOtomat = BirlesikOtomat(politikalar)
    private val denetleyici = OturumDenetleyicisi(politikalar, birlesikOtomat.minimum)

    // Use case'ler
    val olayIsle = OlayIsleUseCase(denetleyici)
    val oturumuSifirla = OturumuSifirlaUseCase(denetleyici)
    val anlikGorunum = AnlikGorunumUseCase(denetleyici)
    val guvenliOlaylar = GuvenliOlaylariHesaplaUseCase(politikalar)
    val izDenetle = IzDenetleUseCase(birlesikOtomat)
    val ornekIzler = OrnekIzleriGetirUseCase()
    val politikaOzetleri = PolitikaOzetleriniGetirUseCase(politikalar)
    val bilesimRaporu = BilesimRaporuUseCase(birlesikOtomat, politikalar)
    val denklik = DuzgunIfadeDenkligiUseCase(politikalar)
    val gecikmeOlc = GecikmeOlcUseCase(birlesikOtomat, politikalar)

    /** ViewModel fabrikası: ViewModel'lere yalnızca use case'ler verilir. */
    val viewModelFabrikasi: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
            modelClass.isAssignableFrom(SimulatorViewModel::class.java) ->
                SimulatorViewModel(olayIsle, oturumuSifirla, anlikGorunum, guvenliOlaylar) as T
            modelClass.isAssignableFrom(IzAnalizViewModel::class.java) ->
                IzAnalizViewModel(izDenetle, ornekIzler) as T
            modelClass.isAssignableFrom(OtomatViewModel::class.java) ->
                OtomatViewModel(politikaOzetleri, bilesimRaporu, denklik, gecikmeOlc) as T
            else -> throw IllegalArgumentException("Bilinmeyen ViewModel: ${modelClass.name}")
        }
    }
}
