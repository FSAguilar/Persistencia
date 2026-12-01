package com.example.persistencia.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pokemon_detalle_cache")
data class PokemonDetalleCacheEntity(
    @PrimaryKey val id: Int,
    val nombre: String,
    val imagenUrl: String,
    val tiposJson: String,
    val estadisticasJson: String
)
