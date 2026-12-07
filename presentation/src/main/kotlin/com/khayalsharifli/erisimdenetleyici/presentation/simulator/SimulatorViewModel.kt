package com.khayalsharifli.erisimdenetleyici.presentation.simulator

import androidx.lifecycle.ViewModel
import com.khayalsharifli.erisimdenetleyici.domain.model.DenetimAdimi
import com.khayalsharifli.erisimdenetleyici.domain.model.Olay
import com.khayalsharifli.erisimdenetleyici.domain.model.PolitikaKimligi
import com.khayalsharifli.erisimdenetleyici.domain.usecase.AnlikGorunumUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.GuvenliOlaylariHesaplaUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OlayIsleUseCase
import com.khayalsharifli.erisimdenetleyici.domain.usecase.OturumuSifirlaUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Simülatör ekranının tek doğruluk kaynağı olan durum nesnesi. */
data class SimulatorUiState(
    val gorunum: DenetimAdimi,
    val iz: List<Olay> = emptyList(),
    val ihlalUretenOlaylar: Map<Olay, PolitikaKimligi?> = emptyMap()
)

/**
 * Canlı oturum simülatörü. Hiçbir iş kuralı içermez; kullanıcı eylemlerini use case'lere
 * iletir ve dönen sonucu UiState'e yazar.
 */
class SimulatorViewModel(
    private val olayIsle: OlayIsleUseCase,
    private val oturumuSifirla: OturumuSifirlaUseCase,
    private val anlikGorunum: AnlikGorunumUseCase,
    private val guvenliOlaylar: GuvenliOlaylariHesaplaUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(baslangicDurumu())
    val state: StateFlow<SimulatorUiState> = _state.asStateFlow()

    private fun baslangicDurumu(): SimulatorUiState {
        val g = anlikGorunum()
        return SimulatorUiState(gorunum = g, ihlalUretenOlaylar = guvenliOlaylar(g))
    }

    fun olayGonder(olay: Olay) {
        val g = olayIsle(olay)
        _state.value = SimulatorUiState(
            gorunum = g,
            iz = _state.value.iz + olay,
            ihlalUretenOlaylar = guvenliOlaylar(g)
        )
    }

    fun sifirla() {
        val g = oturumuSifirla()
        _state.value = SimulatorUiState(gorunum = g, ihlalUretenOlaylar = guvenliOlaylar(g))
    }
}
