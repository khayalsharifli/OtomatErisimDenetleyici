package com.khayalsharifli.erisimdenetleyici

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import com.khayalsharifli.erisimdenetleyici.presentation.izanaliz.IzAnalizViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.otomat.OtomatViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.simulator.SimulatorViewModel
import com.khayalsharifli.erisimdenetleyici.ui.AnaEkran
import com.khayalsharifli.erisimdenetleyici.ui.tema.ErisimDenetleyiciTema

class MainActivity : ComponentActivity() {

    private val konteyner by lazy { UygulamaKonteyneri() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ErisimDenetleyiciTema {
                AnaEkran(
                    simulatorViewModel = viewModel<SimulatorViewModel>(factory = konteyner.viewModelFabrikasi),
                    izAnalizViewModel = viewModel<IzAnalizViewModel>(factory = konteyner.viewModelFabrikasi),
                    otomatViewModel = viewModel<OtomatViewModel>(factory = konteyner.viewModelFabrikasi)
                )
            }
        }
    }
}
