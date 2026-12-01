package com.example.persistencia.data.remote

import com.google.gson.annotations.SerializedName
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface PokeApiService {
    @GET("pokemon")
    suspend fun obtenerPokemones(
        @Query("limit") limite: Int,
        @Query("offset") desplazamiento: Int
    ): PokemonListaDto

    @GET("pokemon/{nombre}")
    suspend fun obtenerPokemon(@Path("nombre") nombre: String): PokemonDetalleDto
}

data class PokemonListaDto(val results: List<PokemonListaItemDto>)
data class PokemonListaItemDto(val name: String, val url: String)

data class PokemonDetalleDto(
    val id: Int,
    val name: String,
    val sprites: SpritesDto,
    val types: List<TipoSlotDto>,
    val stats: List<EstadisticaSlotDto>
)

data class SpritesDto(
    @SerializedName("front_default") val frontDefault: String?,
    val other: OtrosSpritesDto?
)
data class OtrosSpritesDto(
    @SerializedName("official-artwork") val officialArtwork: ArteOficialDto?
)
data class ArteOficialDto(@SerializedName("front_default") val frontDefault: String?)
data class TipoSlotDto(val slot: Int, val type: NombreDto)
data class EstadisticaSlotDto(@SerializedName("base_stat") val baseStat: Int, val stat: NombreDto)
data class NombreDto(val name: String)
