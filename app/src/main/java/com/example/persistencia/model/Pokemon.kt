package com.example.persistencia.model

data class PokemonResumen(
    val id: Int,
    val nombre: String,
    val imagenUrl: String
)

data class PokemonDetalle(
    val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val tipos: List<String>,
    val estadisticas: List<Estadistica>
) {
    fun aResumen() = PokemonResumen(id, nombre, imagenUrl)
}

data class Estadistica(val nombre: String, val valor: Int)
