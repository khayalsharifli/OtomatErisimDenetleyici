package com.khayalsharifli.erisimdenetleyici.presentation.otomat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khayalsharifli.erisimdenetleyici.domain.usecase.BilesimRaporu
import com.khayalsharifli.erisimdenetleyici.domain.usecase.BilesimRaporuUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.DenklikSatiri
import com.khayalsharifli.erisimdenetleyici.domain.usecase.DuzgunIfadeDenkligiUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.GecikmeOlcUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.GecikmeOlcumu
import com.khayalsharifli.erisimdenetleyici.domain.usecase.PolitikaOzeti
import com.khayalsharifli.erisimdenetleyici.domain.usecase.PolitikaOzetleriniGetirUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class OtomatUiState(
    val yukleniyor: Boolean = true,
    val politikalar: List<PolitikaOzeti> = emptyList(),
    val bilesim: BilesimRaporu? = null,
    val denklik: List<DenklikSatiri> = emptyList(),
    val gecikme: GecikmeOlcumu? = null,
    val gecikmeOlculuyor: Boolean = false
)

/** Otomat bilgisi ekranı: politikalar, çarpım/minimizasyon, düzgün ifade denkliği, gecikme. */
class OtomatViewModel(
    private val politikaOzetleri: PolitikaOzetleriniGetirUseCase,
    private val bilesimRaporu: BilesimRaporuUseCase,
    private val denklik: DuzgunIfadeDenkligiUseCase,
    private val gecikmeOlc: GecikmeOlcUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(OtomatUiState())
    val state: StateFlow<OtomatUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val (p, b, d) = withContext(Dispatchers.Default) {
                Triple(politikaOzetleri(), bilesimRaporu(), denklik())
            }
            _state.update { it.copy(yukleniyor = false, politikalar = p, bilesim = b, denklik = d) }
        }
    }

    fun gecikmeyiOlc() {
        if (_state.value.gecikmeOlculuyor) return
        _state.update { it.copy(gecikmeOlculuyor = true) }
        viewModelScope.launch {
            val olcum = withContext(Dispatchers.Default) { gecikmeOlc() }
            _state.update { it.copy(gecikme = olcum, gecikmeOlculuyor = false) }
        }
    }
}
