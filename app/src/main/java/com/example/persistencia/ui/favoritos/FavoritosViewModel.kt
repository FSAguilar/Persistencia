package com.example.persistencia.ui.favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.persistencia.data.FavoritosRepository
import com.example.persistencia.data.local.PokemonDatabase
import com.example.persistencia.model.PokemonResumen
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritosUiState(
    val favoritos: List<PokemonResumen> = emptyList(),
    val cargando: Boolean = true,
    val ordenadoPorNombre: Boolean = false
)

class FavoritosViewModel(application: Application) : AndroidViewModel(application) {
    private val repositorio = FavoritosRepository(PokemonDatabase.obtener(application).favoritoDao())
    private val ordenarPorNombre = MutableStateFlow(false)

    val uiState: StateFlow<FavoritosUiState> = ordenarPorNombre
        .flatMapLatest { porNombre ->
            repositorio.observarFavoritos(porNombre).map {
                FavoritosUiState(
                    favoritos = it,
                    cargando = false,
                    ordenadoPorNombre = porNombre
                )
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = FavoritosUiState()
        )

    fun alternarOrden() {
        ordenarPorNombre.value = !ordenarPorNombre.value
    }

    fun quitar(pokemon: PokemonResumen) {
        viewModelScope.launch { repositorio.quitar(pokemon.id) }
    }
}
