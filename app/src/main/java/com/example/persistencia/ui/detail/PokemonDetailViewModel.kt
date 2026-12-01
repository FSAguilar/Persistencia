package com.example.persistencia.ui.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.persistencia.data.FavoritosRepository
import com.example.persistencia.data.PokemonRepository
import com.example.persistencia.data.local.PokemonDatabase
import com.example.persistencia.model.PokemonDetalle
import com.example.persistencia.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonDetailUiState(
    val detalle: PokemonDetalle? = null,
    val cargando: Boolean = true,
    val error: String? = null,
    val esFavorito: Boolean = false
)

class PokemonDetailViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val baseDeDatos = PokemonDatabase.obtener(application)
    private val repositorio = PokemonRepository(
        baseDeDatos.pokemonCacheDao(),
        baseDeDatos.pokemonDetalleCacheDao()
    )
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())
    private val nombre = checkNotNull(savedStateHandle.get<String>(ARG_NOMBRE))
    private val estadoApi = MutableStateFlow(PokemonDetailUiState())

    val uiState: StateFlow<PokemonDetailUiState> = combine(
        estadoApi,
        favoritosRepositorio.observarIds()
    ) { estado, ids ->
        val id = estado.detalle?.id
        estado.copy(esFavorito = id != null && id in ids)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PokemonDetailUiState()
    )

    init { cargar() }

    fun cargar() {
        viewModelScope.launch {
            val guardado = repositorio.obtenerPokemonGuardado(nombre)
            if (guardado != null) {
                estadoApi.value = PokemonDetailUiState(detalle = guardado, cargando = false)
            } else {
                estadoApi.update { it.copy(cargando = true, error = null) }
            }
            when (val resultado = repositorio.obtenerPokemon(nombre)) {
                is Resultado.Exito -> estadoApi.value = PokemonDetailUiState(detalle = resultado.datos, cargando = false)
                is Resultado.Error -> if (guardado == null) {
                    estadoApi.update { it.copy(cargando = false, error = resultado.mensaje) }
                }
            }
        }
    }

    fun alternarFavorito() {
        val estado = uiState.value
        val detalle = estado.detalle ?: return
        viewModelScope.launch {
            if (estado.esFavorito) favoritosRepositorio.quitar(detalle.id)
            else favoritosRepositorio.agregar(detalle.aResumen())
        }
    }

    companion object { const val ARG_NOMBRE = "nombre" }
}
