package com.yurifarias.ctbrothers.data.local

import androidx.room.AutoMigration
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/**
 * Banco de dados local do app.
 *
 * Sempre que uma tabela ou coluna mudar, é preciso aumentar a [version] e
 * criar a migração. O esquema de cada versão é exportado para `app/schemas`
 * (e vai para o Git). NUNCA edite um arquivo de esquema antigo.
 *
 * Histórico de versões:
 * - 1: tabela de alunos.
 * - 2: tabelas de planos e de matrículas.
 */
@Database(
    entities = [StudentEntity::class, PlanEntity::class, EnrollmentEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
    exportSchema = true,
)
@TypeConverters(DateConverters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun studentDao(): StudentDao

    abstract fun planDao(): PlanDao

    abstract fun enrollmentDao(): EnrollmentDao

    companion object {
        const val DATABASE_NAME = "ctbrothers.db"
    }
}