package com.example.persistencia.data

import com.example.persistencia.data.local.PokemonCacheDao
import com.example.persistencia.data.local.PokemonCacheEntity
import com.example.persistencia.data.local.PokemonDetalleCacheDao
import com.example.persistencia.data.local.PokemonDetalleCacheEntity
import com.example.persistencia.data.remote.ArteOficialDto
import com.example.persistencia.data.remote.EstadisticaSlotDto
import com.example.persistencia.data.remote.NombreDto
import com.example.persistencia.data.remote.OtrosSpritesDto
import com.example.persistencia.data.remote.PokeApiService
import com.example.persistencia.data.remote.PokemonDetalleDto
import com.example.persistencia.data.remote.PokemonListaDto
import com.example.persistencia.data.remote.PokemonListaItemDto
import com.example.persistencia.data.remote.SpritesDto
import com.example.persistencia.data.remote.TipoSlotDto
import com.example.persistencia.util.Resultado
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PokemonRepositoryTest {
    @Test
    fun `usa la cantidad guardada como offset y persiste la pagina`() = runTest {
        val dao = CacheDaoFalso(listOf(PokemonCacheEntity(1, "bulbasaur", "1.png")))
        val api = ApiFalsa()
        val repositorio = PokemonRepository(dao, DetalleDaoFalso(), api)

        val resultado = repositorio.cargarSiguientePagina(20)

        assertEquals(1, api.ultimoOffset)
        assertEquals(2, dao.contar())
        assertEquals(1, (resultado as Resultado.Exito<Int>).datos)
    }

    @Test
    fun `un error de red no borra la cache`() = runTest {
        val dao = CacheDaoFalso(listOf(PokemonCacheEntity(1, "bulbasaur", "1.png")))
        val repositorio = PokemonRepository(dao, DetalleDaoFalso(), ApiFalsa(fallar = true))

        val resultado = repositorio.cargarSiguientePagina(20)

        assertTrue(resultado is Resultado.Error)
        assertEquals(1, dao.contar())
    }

    @Test
    fun `actualizar reemplaza la cache desde la primera pagina`() = runTest {
        val dao = CacheDaoFalso(listOf(PokemonCacheEntity(1, "bulbasaur", "1.png")))
        val api = ApiFalsa()
        val repositorio = PokemonRepository(dao, DetalleDaoFalso(), api)

        repositorio.actualizarCache(20)

        assertEquals(0, api.ultimoOffset)
        assertEquals(listOf(2), dao.observarTodos().first().map { it.id })
    }

    @Test
    fun `actualizar conserva la cache si falla la red`() = runTest {
        val dao = CacheDaoFalso(listOf(PokemonCacheEntity(1, "bulbasaur", "1.png")))
        val repositorio = PokemonRepository(dao, DetalleDaoFalso(), ApiFalsa(fallar = true))

        val resultado = repositorio.actualizarCache(20)

        assertTrue(resultado is Resultado.Error)
        assertEquals(listOf(1), dao.observarTodos().first().map { it.id })
    }

    @Test
    fun `guarda el detalle descargado para abrirlo sin red`() = runTest {
        val detalleDao = DetalleDaoFalso()
        val repositorio = PokemonRepository(CacheDaoFalso(emptyList()), detalleDao, ApiFalsa())

        repositorio.obtenerPokemon("bulbasaur")

        assertEquals("bulbasaur", repositorio.obtenerPokemonGuardado("bulbasaur")?.nombre)
        assertEquals(listOf("grass"), repositorio.obtenerPokemonGuardado("bulbasaur")?.tipos)
    }
}

private class CacheDaoFalso(iniciales: List<PokemonCacheEntity>) : PokemonCacheDao {
    private val datos = MutableStateFlow(iniciales)
    override fun observarTodos(): Flow<List<PokemonCacheEntity>> = datos
    override suspend fun contar() = datos.value.size
    override suspend fun insertarTodos(pokemones: List<PokemonCacheEntity>) {
        datos.value = (datos.value + pokemones).distinctBy { it.id }.sortedBy { it.id }
    }
    override suspend fun eliminarTodos() {
        datos.value = emptyList()
    }
}

private class DetalleDaoFalso : PokemonDetalleCacheDao {
    private val datos = mutableMapOf<String, PokemonDetalleCacheEntity>()
    override suspend fun obtenerPorNombre(nombre: String) = datos[nombre]
    override suspend fun insertar(detalle: PokemonDetalleCacheEntity) {
        datos[detalle.nombre] = detalle
    }
}

private class ApiFalsa(private val fallar: Boolean = false) : PokeApiService {
    var ultimoOffset = -1
    override suspend fun obtenerPokemones(limite: Int, desplazamiento: Int): PokemonListaDto {
        ultimoOffset = desplazamiento
        if (fallar) error("sin red")
        return PokemonListaDto(listOf(PokemonListaItemDto("ivysaur", "https://pokeapi.co/api/v2/pokemon/2/")))
    }

    override suspend fun obtenerPokemon(nombre: String) = PokemonDetalleDto(
        id = 1,
        name = nombre,
        sprites = SpritesDto(frontDefault = "https://example.com/sprite.png", other = OtrosSpritesDto(ArteOficialDto(null))),
        types = listOf(TipoSlotDto(1, NombreDto("grass"))),
        stats = listOf(EstadisticaSlotDto(45, NombreDto("hp")))
    )
}
