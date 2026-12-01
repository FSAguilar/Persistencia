package com.example.persistencia.ui.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.EditNote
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.persistencia.ui.components.nombreVisible

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PokemonDetailScreen(
    onVolver: () -> Unit,
    onEditarNota: (Int) -> Unit,
    viewModel: PokemonDetailViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val detalle = uiState.detalle
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(detalle?.nombre?.nombreVisible() ?: "Detalle") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    if (detalle != null) {
                        if (uiState.esFavorito) {
                            IconButton(onClick = { onEditarNota(detalle.id) }) {
                                Icon(Icons.Default.EditNote, contentDescription = "Editar nota")
                            }
                        }
                        IconButton(onClick = viewModel::alternarFavorito) {
                            Icon(
                                if (uiState.esFavorito) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = if (uiState.esFavorito) "Quitar de favoritos" else "Agregar a favoritos"
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    ) { padding ->
        when {
            uiState.cargando -> Column(
                Modifier.padding(padding).fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) { CircularProgressIndicator() }
            uiState.error != null -> Column(
                Modifier.padding(padding).fillMaxSize().padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(uiState.error.orEmpty(), textAlign = TextAlign.Center)
                Button(onClick = viewModel::cargar, modifier = Modifier.padding(top = 12.dp)) { Text("Reintentar") }
            }
            detalle != null -> LazyColumn(
                modifier = Modifier.padding(padding).fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    AsyncImage(
                        model = detalle.imagenUrl,
                        contentDescription = "Imagen de ${detalle.nombre}",
                        modifier = Modifier.fillMaxWidth().padding(24.dp),
                        contentScale = ContentScale.Fit
                    )
                    Text("#${detalle.id}", style = MaterialTheme.typography.titleMedium)
                    Text(
                        detalle.nombre.nombreVisible(),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text("Tipos: ${detalle.tipos.joinToString { it.nombreVisible() }}")
                }
                item {
                    Text("Estadísticas", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                }
                items(detalle.estadisticas) { estadistica ->
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(estadistica.nombre.nombreVisible())
                        Text(estadistica.valor.toString(), fontWeight = FontWeight.Bold)
                    }
                }
                item { Text("", modifier = Modifier.padding(8.dp)) }
            }
        }
    }
}
