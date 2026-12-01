package com.example.persistencia.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.persistencia.ui.detail.PokemonDetailScreen
import com.example.persistencia.ui.detail.PokemonDetailViewModel
import com.example.persistencia.ui.favoritos.FavoritosScreen
import com.example.persistencia.ui.list.PokemonListScreen
import com.example.persistencia.ui.nota.NotaScreen
import com.example.persistencia.ui.nota.NotaViewModel

private const val RUTA_LISTA = "lista"
private const val RUTA_DETALLE = "detalle"
private const val RUTA_FAVORITOS = "favoritos"
private const val RUTA_NOTA = "nota"

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = RUTA_LISTA) {
        composable(RUTA_LISTA) {
            PokemonListScreen(
                onPokemonClick = { navController.navigate("$RUTA_DETALLE/${Uri.encode(it)}") },
                onVerFavoritos = { navController.navigate(RUTA_FAVORITOS) }
            )
        }
        composable(
            route = "$RUTA_DETALLE/{${PokemonDetailViewModel.ARG_NOMBRE}}",
            arguments = listOf(navArgument(PokemonDetailViewModel.ARG_NOMBRE) { type = NavType.StringType })
        ) {
            PokemonDetailScreen(
                onVolver = { navController.popBackStack() },
                onEditarNota = { navController.navigate("$RUTA_NOTA/$it") }
            )
        }
        composable(RUTA_FAVORITOS) {
            FavoritosScreen(
                onVolver = { navController.popBackStack() },
                onPokemonClick = { navController.navigate("$RUTA_DETALLE/${Uri.encode(it)}") }
            )
        }
        composable(
            route = "$RUTA_NOTA/{${NotaViewModel.ARG_ID}}",
            arguments = listOf(navArgument(NotaViewModel.ARG_ID) { type = NavType.IntType })
        ) {
            NotaScreen(onVolver = { navController.popBackStack() })
        }
    }
}
