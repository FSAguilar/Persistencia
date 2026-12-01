package com.example.persistencia.data

import com.example.persistencia.data.local.FavoritoEntity
import com.example.persistencia.data.local.PokemonCacheEntity
import com.example.persistencia.data.local.PokemonDetalleCacheEntity
import com.example.persistencia.data.remote.PokemonDetalleDto
import com.example.persistencia.data.remote.PokemonListaItemDto
import com.example.persistencia.model.Estadistica
import com.example.persistencia.model.PokemonDetalle
import com.example.persistencia.model.PokemonResumen
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

private val gson = Gson()
private val tipoListaString = object : TypeToken<List<String>>() {}.type
private val tipoListaEstadistica = object : TypeToken<List<Estadistica>>() {}.type

fun FavoritoEntity.aResumen() = PokemonResumen(id, nombre, imagenUrl)
fun PokemonResumen.aEntidad() = FavoritoEntity(id, nombre, imagenUrl)
fun PokemonCacheEntity.aResumen() = PokemonResumen(id, nombre, imagenUrl)
fun PokemonResumen.aEntidadCache() = PokemonCacheEntity(id, nombre, imagenUrl)

fun PokemonDetalle.aEntidadCache() = PokemonDetalleCacheEntity(
    id = id,
    nombre = nombre,
    imagenUrl = imagenUrl,
    tiposJson = gson.toJson(tipos),
    estadisticasJson = gson.toJson(estadisticas)
)

fun PokemonDetalleCacheEntity.aDetalle() = PokemonDetalle(
    id = id,
    nombre = nombre,
    imagenUrl = imagenUrl,
    tipos = gson.fromJson<List<String>>(tiposJson, tipoListaString),
    estadisticas = gson.fromJson<List<Estadistica>>(estadisticasJson, tipoListaEstadistica)
)

fun PokemonListaItemDto.aResumen(): PokemonResumen {
    val id = url.trimEnd('/').substringAfterLast('/').toInt()
    return PokemonResumen(
        id = id,
        nombre = name,
        imagenUrl = "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png"
    )
}

fun PokemonDetalleDto.aDetalle() = PokemonDetalle(
    id = id,
    nombre = name,
    imagenUrl = sprites.other?.officialArtwork?.frontDefault
        ?: sprites.frontDefault
        ?: "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/$id.png",
    tipos = types.sortedBy { it.slot }.map { it.type.name },
    estadisticas = stats.map { Estadistica(it.stat.name, it.baseStat) }
)
