package com.example.persistencia.data

import com.example.persistencia.data.remote.PokemonListaItemDto
import com.example.persistencia.model.Estadistica
import com.example.persistencia.model.PokemonDetalle
import org.junit.Assert.assertEquals
import org.junit.Test

class MapeadoresTest {
    @Test
    fun `extrae el id y construye la imagen desde la url de la api`() {
        val pokemon = PokemonListaItemDto("bulbasaur", "https://pokeapi.co/api/v2/pokemon/1/").aResumen()

        assertEquals(1, pokemon.id)
        assertEquals("bulbasaur", pokemon.nombre)
        assertEquals(
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/pokemon/other/official-artwork/1.png",
            pokemon.imagenUrl
        )
    }

    @Test
    fun `serializa y restaura el detalle de la cache`() {
        val original = PokemonDetalle(
            id = 1,
            nombre = "bulbasaur",
            imagenUrl = "1.png",
            tipos = listOf("grass", "poison"),
            estadisticas = listOf(Estadistica("hp", 45), Estadistica("attack", 49))
        )

        assertEquals(original, original.aEntidadCache().aDetalle())
    }
}
