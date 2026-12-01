package com.example.persistencia.ui.list

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.persistencia.model.PokemonResumen
import com.example.persistencia.ui.components.PokemonCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonListScreen(
    onPokemonClick: (String) -> Unit,
    onVerFavoritos: () -> Unit,
    viewModel: PokemonListViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Pokédex") },
                actions = {
                    IconButton(onClick = viewModel::actualizar, enabled = !uiState.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar lista")
                    }
                    IconButton(onClick = onVerFavoritos) {
                        BadgedBox(
                            badge = { Badge { Text(uiState.favoritosIds.size.toString()) } }
                        ) {
                            Icon(
                                Icons.Default.Favorite,
                                contentDescription = "Ver favoritos, ${uiState.favoritosIds.size} favoritos"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        PokemonListContent(
            uiState = uiState,
            onPokemonClick = onPokemonClick,
            onFavoritoClick = viewModel::alternarFavorito,
            onReintentar = viewModel::cargarMas,
            modifier = Modifier.padding(padding)
        )
    }
}

@Composable
private fun PokemonListContent(
    uiState: PokemonListUiState,
    onPokemonClick: (String) -> Unit,
    onFavoritoClick: (PokemonResumen) -> Unit,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (uiState.pokemones.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            when {
                uiState.cargando -> CircularProgressIndicator()
                uiState.error != null -> EstadoError(uiState.error, onReintentar)
                else -> Text("No hay pokémon disponibles")
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(160.dp),
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(uiState.pokemones, key = { it.id }) { pokemon ->
            PokemonCard(
                pokemon = pokemon,
                esFavorito = pokemon.id in uiState.favoritosIds,
                onClick = { onPokemonClick(pokemon.nombre) },
                onFavoritoClick = { onFavoritoClick(pokemon) }
            )
        }
        if (uiState.hayMas || uiState.cargando || uiState.error != null) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Box(Modifier.padding(12.dp), contentAlignment = Alignment.Center) {
                    when {
                        uiState.cargando -> CircularProgressIndicator()
                        uiState.error != null -> EstadoError(uiState.error, onReintentar)
                        else -> Button(onClick = onReintentar) { Text("Cargar más") }
                    }
                }
            }
        }
    }
}

@Composable
private fun EstadoError(mensaje: String, onReintentar: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(mensaje, textAlign = TextAlign.Center)
        Button(onClick = onReintentar) { Text("Reintentar") }
    }
}
