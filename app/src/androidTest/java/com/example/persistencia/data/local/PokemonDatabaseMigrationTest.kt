package com.example.persistencia.data.local

import android.content.Context
import androidx.room.Room
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PokemonDatabaseMigrationTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val nombreDb = "migracion-test.db"

    @Before
    fun preparar() { context.deleteDatabase(nombreDb) }

    @After
    fun limpiar() { context.deleteDatabase(nombreDb) }

    @Test
    fun migracionDeUnoATresConservaFavoritosYCreaCachesYNota() {
        val configuracion = SupportSQLiteOpenHelper.Configuration.builder(context)
            .name(nombreDb)
            .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    db.execSQL(
                        "CREATE TABLE IF NOT EXISTS `favoritos` (" +
                            "`id` INTEGER NOT NULL, `nombre` TEXT NOT NULL, " +
                            "`imagenUrl` TEXT NOT NULL, `agregadoEn` INTEGER NOT NULL, " +
                            "PRIMARY KEY(`id`))"
                    )
                }
                override fun onUpgrade(db: SupportSQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
            }).build()
        FrameworkSQLiteOpenHelperFactory().create(configuracion).use { helper ->
            helper.writableDatabase.execSQL(
                "INSERT INTO favoritos VALUES (1, 'bulbasaur', '1.png', 1000)"
            )
        }

        val database = Room.databaseBuilder(context, PokemonDatabase::class.java, nombreDb)
            .addMigrations(PokemonDatabase.MIGRACION_1_2, PokemonDatabase.MIGRACION_2_3)
            .build()

        runBlocking {
            assertEquals(1, database.favoritoDao().observarFavoritos().first().single().id)
            assertEquals(0, database.pokemonCacheDao().contar())
        }
        val tablaExiste = database.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='pokemon_cache'"
        ).use { it.moveToFirst() }
        assertTrue(tablaExiste)
        val tablaDetalleExiste = database.openHelper.readableDatabase.query(
            "SELECT name FROM sqlite_master WHERE type='table' AND name='pokemon_detalle_cache'"
        ).use { it.moveToFirst() }
        assertTrue(tablaDetalleExiste)
        val columnaNotaExiste = database.openHelper.readableDatabase.query(
            "PRAGMA table_info(`favoritos`)"
        ).use { cursor ->
            val indiceNombre = cursor.getColumnIndexOrThrow("name")
            var encontrada = false
            while (cursor.moveToNext()) {
                if (cursor.getString(indiceNombre) == "nota") encontrada = true
            }
            encontrada
        }
        assertTrue(columnaNotaExiste)
        val notaEsNula = database.openHelper.readableDatabase.query(
            "SELECT nota FROM favoritos WHERE id = 1"
        ).use { cursor -> cursor.moveToFirst() && cursor.isNull(0) }
        assertTrue(notaEsNula)
        database.close()
    }
}
