package com.yurifarias.ctbrothers.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Banco de dados local do app.
 *
 * Sempre que uma tabela ou coluna mudar, é preciso aumentar a [version]
 * e escrever uma migração. O esquema de cada versão é exportado para a
 * pasta `app/schemas` (e vai para o Git).
 */
@Database(
    entities = [StudentEntity::class],
    version = 1,
    exportSchema = true,
)
@TypeConverters(DateConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    companion object {
        const val DATABASE_NAME = "ctbrothers.db"
    }
}