package com.khayalsharifli.erisimdenetleyici.presentation.izanaliz

import androidx.lifecycle.ViewModel
import com.khayalsharifli.erisimdenetleyici.domain.model.IzDenetimSonucu
import com.khayalsharifli.erisimdenetleyici.domain.usecase.IzDenetimCiktisi
import com.khayalsharifli.erisimdenetleyici.domain.usecase.IzDenetleUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OrnekIzleriGetirUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class IzAnalizUiState(
    val girdi: String = "",
    val ornekler: List<String> = emptyList(),
    val sonuc: IzDenetimSonucu? = null,
    val hata: String? = null
)

/** Çevrimdışı iz (günlük) analizi ekranı. */
class IzAnalizViewModel(
    private val izDenetle: IzDenetleUseCase,
    ornekIzleriGetir: OrnekIzleriGetirUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(IzAnalizUiState(ornekler = ornekIzleriGetir()))
    val state: StateFlow<IzAnalizUiState> = _state.asStateFlow()

    fun girdiDegisti(metin: String) = _state.update { it.copy(girdi = metin) }

    fun ornekSec(ornek: String) {
        _state.update { it.copy(girdi = ornek) }
        denetle()
    }

    fun denetle() {
        when (val cikti = izDenetle(_state.value.girdi)) {
            is IzDenetimCiktisi.Basarili -> _state.update { it.copy(sonuc = cikti.sonuc, hata = null) }
            is IzDenetimCiktisi.Hata -> _state.update { it.copy(sonuc = null, hata = cikti.mesaj) }
        }
    }

    fun temizle() = _state.update { it.copy(girdi = "", sonuc = null, hata = null) }
}
