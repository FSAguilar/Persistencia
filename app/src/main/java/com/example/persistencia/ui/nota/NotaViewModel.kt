package com.example.persistencia.ui.nota

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.persistencia.data.FavoritosRepository
import com.example.persistencia.data.local.PokemonDatabase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class NotaUiState(
    val nombre: String = "",
    val nota: String = "",
    val cargando: Boolean = true,
    val noEncontrado: Boolean = false,
    val guardado: Boolean = false
)

class NotaViewModel(
    application: Application,
    savedStateHandle: SavedStateHandle
) : AndroidViewModel(application) {
    private val id = checkNotNull(savedStateHandle.get<Int>(ARG_ID))
    private val repositorio = FavoritosRepository(PokemonDatabase.obtener(application).favoritoDao())
    private val _uiState = MutableStateFlow(NotaUiState())
    val uiState: StateFlow<NotaUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val favorito = repositorio.obtenerNota(id)
            _uiState.value = if (favorito == null) {
                NotaUiState(cargando = false, noEncontrado = true)
            } else {
                NotaUiState(nombre = favorito.nombre, nota = favorito.nota.orEmpty(), cargando = false)
            }
        }
    }

    fun cambiarNota(nota: String) {
        _uiState.update { it.copy(nota = nota) }
    }

    fun guardar() {
        if (_uiState.value.cargando || _uiState.value.noEncontrado) return
        viewModelScope.launch {
            repositorio.actualizarNota(id, _uiState.value.nota.ifBlank { null })
            _uiState.update { it.copy(guardado = true) }
        }
    }

    companion object { const val ARG_ID = "id" }
}
