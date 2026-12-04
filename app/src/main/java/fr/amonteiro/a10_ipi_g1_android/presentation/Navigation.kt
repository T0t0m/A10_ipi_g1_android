package fr.amonteiro.a10_ipi_g1_android.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import fr.amonteiro.a10_ipi_g1_android.domain.Weather
import fr.amonteiro.a10_ipi_g1_android.presentation.screens.DetailScreen
import fr.amonteiro.a10_ipi_g1_android.presentation.screens.SearchScreen
import kotlinx.serialization.Serializable

class Routes {
    @kotlinx.serialization.Serializable
    data object SearchRoute : NavKey

    @Serializable
    data class DetailRoute(val weather: Weather) : NavKey
}

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val backStack = rememberNavBackStack(Routes.SearchRoute)
    val mainViewModel: MainViewModel = viewModel()

    //Données de départ : AppNavigation reste affiché pendant toute la navigation,
    //revenir de DetailScreen ne relance donc plus le chargement
    LaunchedEffect("") {
        //Après une rotation, le ViewModel a gardé ses données : on ne recharge pas
        if (mainViewModel.dataList.value.isEmpty()) {
            mainViewModel.loadWeathers("Toulouse")
        }
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryProvider = entryProvider {

            //Route 1 vers notre SearchScreen
            entry<Routes.SearchRoute> {
                SearchScreen(
                    mainViewModel = mainViewModel,
                    onItemClick = { backStack.add(Routes.DetailRoute(it)) }
                )
            }

            //Route 2 vers un écran de détail
            entry<Routes.DetailRoute> { detailRoute ->
                //La route contient directement le Weather cliqué
                DetailScreen(
                    data = detailRoute.weather,
                    onBackClick = { backStack.removeLastOrNull() }
                )
            }
        }
    )
}