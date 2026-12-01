package com.example.persistencia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query

@Dao
interface PokemonDetalleCacheDao {
    @Query("SELECT * FROM pokemon_detalle_cache WHERE nombre = :nombre LIMIT 1")
    suspend fun obtenerPorNombre(nombre: String): PokemonDetalleCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertar(detalle: PokemonDetalleCacheEntity)
}
