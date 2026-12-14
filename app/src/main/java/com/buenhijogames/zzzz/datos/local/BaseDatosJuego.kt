package com.buenhijogames.zzzz.datos.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Base de datos Room para el juego ZzzZ.
 */
@Database(
    entities = [PartidaEntidad::class, PartidaGuardadaEntidad::class],
    version = 6,
    exportSchema = false
)
abstract class BaseDatosJuego : RoomDatabase() {

    abstract fun partidaDao(): PartidaDao

    companion object {
        private const val NOMBRE_BD = "zzzz_database"

        @Volatile
        private var INSTANCIA: BaseDatosJuego? = null

        // Migración 1 -> 2: Se añadió la tabla partidas_guardadas
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `partidas_guardadas` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, 
                        `nombre` TEXT NOT NULL, 
                        `tableroJson` TEXT NOT NULL, 
                        `puntuacion` INTEGER NOT NULL, 
                        `record` INTEGER NOT NULL, 
                        `fichaMaxima` INTEGER NOT NULL, 
                        `fechaCreacion` INTEGER NOT NULL, 
                        `fechaModificacion` INTEGER NOT NULL, 
                        `contadorFichas` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // Migración 2 -> 3: Se añadió nivelId a partida y partidas_guardadas
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE partida ADD COLUMN nivelId INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE partidas_guardadas ADD COLUMN nivelId INTEGER NOT NULL DEFAULT 1")
            }
        }

        // Migración 3 -> 4: (Normalmente un salto al vacío por seguridad, usaba destructive migration antes)
        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // No table structure changes seen in versions, but bumping version
            }
        }

        // Migración 4 -> 5: Se añadió partidaId a partida
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE partida ADD COLUMN partidaId INTEGER DEFAULT NULL")
            }
        }

        // Migración 5 -> 6: Se añade modalidad (Contrarreloj, tiempo restante, Reto Diario, Moderno/Tradicional)
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE partida ADD COLUMN modoContrarreloj INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE partida ADD COLUMN tiempoRestanteSegundos INTEGER NOT NULL DEFAULT 90")
                db.execSQL("ALTER TABLE partida ADD COLUMN esRetoDiario INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE partida ADD COLUMN esModoModerno INTEGER NOT NULL DEFAULT 1")

                db.execSQL("ALTER TABLE partidas_guardadas ADD COLUMN modoContrarreloj INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE partidas_guardadas ADD COLUMN tiempoRestanteSegundos INTEGER NOT NULL DEFAULT 90")
                db.execSQL("ALTER TABLE partidas_guardadas ADD COLUMN esRetoDiario INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE partidas_guardadas ADD COLUMN esModoModerno INTEGER NOT NULL DEFAULT 1")
            }
        }

        fun obtenerInstancia(contexto: Context): BaseDatosJuego {
            return INSTANCIA ?: synchronized(this) {
                val instancia = Room.databaseBuilder(
                    contexto.applicationContext,
                    BaseDatosJuego::class.java,
                    NOMBRE_BD
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    // Eliminamos fallbackToDestructiveMigration() para que NADIE PIERDA DATOS
                    .build()
                INSTANCIA = instancia
                instancia
            }
        }
    }
}

