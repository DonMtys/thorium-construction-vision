package br.com.wallmeter.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration

@Database(
    entities = [
        ProjectEntity::class,
        WallEntity::class,
        OpeningEntity::class,
        MaterialEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun projectDao(): ProjectDao

    companion object {
        private const val DATABASE_NAME = "wallmeter.db"

        /**
         * Migrações do banco. Versão 1: nenhuma ainda.
         * A partir da versão 2, adicionar objetos Migration aqui e cobrir com teste
         * instrumentado (MigrationTestHelper) usando os esquemas exportados em app/schemas.
         */
        val MIGRATIONS: Array<Migration> = emptyArray()

        fun build(context: Context): AppDatabase =
            Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, DATABASE_NAME)
                .addMigrations(*MIGRATIONS)
                .build()
    }
}
