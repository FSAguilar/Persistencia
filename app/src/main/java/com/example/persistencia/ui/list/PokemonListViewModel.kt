package com.example.persistencia.ui.list

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.persistencia.data.FavoritosRepository
import com.example.persistencia.data.PokemonRepository
import com.example.persistencia.data.local.PokemonDatabase
import com.example.persistencia.model.PokemonResumen
import com.example.persistencia.util.Resultado
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PokemonListUiState(
    val pokemones: List<PokemonResumen> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null,
    val hayMas: Boolean = true,
    val favoritosIds: Set<Int> = emptySet()
)

private data class EstadoRed(
    val cargando: Boolean = true,
    val error: String? = null,
    val hayMas: Boolean = true
)

class PokemonListViewModel(application: Application) : AndroidViewModel(application) {
    private val baseDeDatos = PokemonDatabase.obtener(application)
    private val repositorio = PokemonRepository(
        baseDeDatos.pokemonCacheDao(),
        baseDeDatos.pokemonDetalleCacheDao()
    )
    private val favoritosRepositorio = FavoritosRepository(baseDeDatos.favoritoDao())
    private val estadoRed = MutableStateFlow(EstadoRed())

    val uiState: StateFlow<PokemonListUiState> = combine(
        repositorio.observarPokemones(),
        estadoRed,
        favoritosRepositorio.observarIds()
    ) { pokemones, red, favoritosIds ->
        PokemonListUiState(
            pokemones = pokemones,
            cargando = red.cargando,
            error = red.error,
            hayMas = red.hayMas,
            favoritosIds = favoritosIds
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = PokemonListUiState(cargando = true)
    )

    init {
        viewModelScope.launch {
            if (repositorio.hayPokemonesGuardados()) {
                estadoRed.update { it.copy(cargando = false) }
            } else {
                pedirSiguientePagina()
            }
        }
    }

    fun cargarMas() {
        val red = estadoRed.value
        if (red.cargando || !red.hayMas) return
        estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch { pedirSiguientePagina() }
    }

    fun actualizar() {
        if (estadoRed.value.cargando) return
        estadoRed.update { it.copy(cargando = true, error = null) }
        viewModelScope.launch {
            when (val resultado = repositorio.actualizarCache(TAMANO_PAGINA)) {
                is Resultado.Exito -> estadoRed.update {
                    it.copy(cargando = false, hayMas = resultado.datos == TAMANO_PAGINA)
                }
                is Resultado.Error -> estadoRed.update {
                    it.copy(cargando = false, error = resultado.mensaje)
                }
            }
        }
    }

    fun alternarFavorito(pokemon: PokemonResumen) {
        val esFavorito = pokemon.id in uiState.value.favoritosIds
        viewModelScope.launch {
            if (esFavorito) favoritosRepositorio.quitar(pokemon.id)
            else favoritosRepositorio.agregar(pokemon)
        }
    }

    private suspend fun pedirSiguientePagina() {
        when (val resultado = repositorio.cargarSiguientePagina(TAMANO_PAGINA)) {
            is Resultado.Exito -> estadoRed.update {
                it.copy(
                    cargando = false,
                    error = null,
                    hayMas = resultado.datos == TAMANO_PAGINA
                )
            }
            is Resultado.Error -> estadoRed.update {
                it.copy(cargando = false, error = resultado.mensaje)
            }
        }
    }

    private companion object { const val TAMANO_PAGINA = 20 }
}
