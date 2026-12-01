package com.example.persistencia.data

import com.example.persistencia.data.local.PokemonCacheDao
import com.example.persistencia.data.local.PokemonDetalleCacheDao
import com.example.persistencia.data.remote.PokeApiService
import com.example.persistencia.data.remote.RetrofitClient
import com.example.persistencia.model.PokemonDetalle
import com.example.persistencia.model.PokemonResumen
import com.example.persistencia.util.Resultado
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PokemonRepository(
    private val cacheDao: PokemonCacheDao,
    private val detalleCacheDao: PokemonDetalleCacheDao,
    private val api: PokeApiService = RetrofitClient.api
) {
    fun observarPokemones(): Flow<List<PokemonResumen>> =
        cacheDao.observarTodos().map { lista -> lista.map { it.aResumen() } }

    suspend fun hayPokemonesGuardados() = cacheDao.contar() > 0

    suspend fun cargarSiguientePagina(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = api.obtenerPokemones(limite, cacheDao.contar()).results.map { it.aResumen() }
        cacheDao.insertarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    suspend fun actualizarCache(limite: Int): Resultado<Int> = llamarApi {
        val nuevos = api.obtenerPokemones(limite, 0).results.map { it.aResumen() }
        cacheDao.reemplazarTodos(nuevos.map { it.aEntidadCache() })
        nuevos.size
    }

    suspend fun obtenerPokemonGuardado(nombre: String): PokemonDetalle? =
        detalleCacheDao.obtenerPorNombre(nombre)?.aDetalle()

    suspend fun obtenerPokemon(nombre: String): Resultado<PokemonDetalle> =
        llamarApi {
            api.obtenerPokemon(nombre).aDetalle().also {
                detalleCacheDao.insertar(it.aEntidadCache())
            }
        }
}

private suspend fun <T> llamarApi(bloque: suspend () -> T): Resultado<T> =
    try {
        Resultado.Exito(bloque())
    } catch (error: CancellationException) {
        throw error
    } catch (error: Exception) {
        Resultado.Error(error.message ?: "No se pudo conectar con el servidor")
    }
