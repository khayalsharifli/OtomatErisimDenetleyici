package com.khayalsharifli.erisimdenetleyici.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.khayalsharifli.erisimdenetleyici.presentation.izanaliz.IzAnalizViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.otomat.OtomatViewModel
import com.khayalsharifli.erisimdenetleyici.presentation.simulator.SimulatorViewModel
import com.khayalsharifli.erisimdenetleyici.ui.izanaliz.IzAnalizEkrani
import com.khayalsharifli.erisimdenetleyici.ui.otomat.OtomatEkrani
import com.khayalsharifli.erisimdenetleyici.ui.simulator.SimulatorEkrani

/** Alt gezinti sekmeleri */
enum class Sekme(val rota: String, val baslik: String, val ikon: ImageVector) {
    SIMULATOR("simulator", "Simülatör", Icons.Filled.PlayCircle),
    IZ_ANALIZ("iz-analiz", "İz Analizi", Icons.Filled.ListAlt),
    OTOMAT("otomat", "Otomatlar", Icons.Filled.AccountTree)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnaEkran(
    simulatorViewModel: SimulatorViewModel,
    izAnalizViewModel: IzAnalizViewModel,
    otomatViewModel: OtomatViewModel
) {
    val navController = rememberNavController()
    val geriYigin by navController.currentBackStackEntryAsState()
    val mevcutRota = geriYigin?.destination

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text("Otomat Tabanlı Erişim Denetleyici", fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleMedium)
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 0.dp) {
                Sekme.entries.forEach { sekme ->
                    val secili = mevcutRota?.hierarchy?.any { it.route == sekme.rota } == true
                    NavigationBarItem(
                        selected = secili,
                        onClick = {
                            navController.navigate(sekme.rota) {
                                popUpTo(navController.graph.startDestinationId) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(sekme.ikon, contentDescription = sekme.baslik) },
                        label = { Text(sekme.baslik) }
                    )
                }
            }
        }
    ) { icPadding ->
        NavHost(
            modifier = Modifier.padding(icPadding).background(MaterialTheme.colorScheme.background),
            navController = navController,
            startDestination = Sekme.SIMULATOR.rota
        ) {
            composable(Sekme.SIMULATOR.rota) { SimulatorEkrani(simulatorViewModel) }
            composable(Sekme.IZ_ANALIZ.rota) { IzAnalizEkrani(izAnalizViewModel) }
            composable(Sekme.OTOMAT.rota) { OtomatEkrani(otomatViewModel) }
        }
    }
}
