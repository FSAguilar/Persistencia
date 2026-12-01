package com.example.persistencia.data

import com.example.persistencia.data.local.FavoritoDao
import com.example.persistencia.model.PokemonResumen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FavoritosRepository(private val dao: FavoritoDao) {
    fun observarFavoritos(porNombre: Boolean = false): Flow<List<PokemonResumen>> =
        (if (porNombre) dao.observarFavoritosPorNombre() else dao.observarFavoritos())
            .map { lista -> lista.map { it.aResumen() } }

    fun observarIds(): Flow<Set<Int>> =
        dao.observarIdsFavoritos().map { it.toSet() }

    suspend fun agregar(pokemon: PokemonResumen) = dao.insertar(pokemon.aEntidad())
    suspend fun quitar(id: Int) = dao.eliminarPorId(id)

    suspend fun obtenerNota(id: Int): FavoritoNota? = dao.obtenerPorId(id)?.let {
        FavoritoNota(it.nombre, it.nota)
    }

    suspend fun actualizarNota(id: Int, nota: String?) = dao.actualizarNota(id, nota)
}

data class FavoritoNota(val nombre: String, val nota: String?)
