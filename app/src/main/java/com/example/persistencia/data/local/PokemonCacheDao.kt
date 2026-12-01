package com.example.persistencia.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface PokemonCacheDao {
    @Query("SELECT * FROM pokemon_cache ORDER BY id ASC")
    fun observarTodos(): Flow<List<PokemonCacheEntity>>

    @Query("SELECT COUNT(*) FROM pokemon_cache")
    suspend fun contar(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertarTodos(pokemones: List<PokemonCacheEntity>)

    @Query("DELETE FROM pokemon_cache")
    suspend fun eliminarTodos()

    @Transaction
    suspend fun reemplazarTodos(pokemones: List<PokemonCacheEntity>) {
        eliminarTodos()
        insertarTodos(pokemones)
    }
}
