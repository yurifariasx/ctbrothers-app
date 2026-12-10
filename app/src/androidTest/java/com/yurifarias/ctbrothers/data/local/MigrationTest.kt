package com.yurifarias.ctbrothers.data.local

import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigrationTest {

    // Cria bancos em versões antigas a partir dos arquivos de esquema exportados.
    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java,
    )

    @Test
    fun migracaoDe1Para2MantemOsAlunos() {
        // Banco na versão 1, com um aluno fictício.
        helper.createDatabase(TEST_DB, 1).apply {
            execSQL(
                "INSERT INTO students (id, full_name, phone, birth_date, email, " +
                        "emergency_contact_name, emergency_contact_phone, status, joined_at, notes) " +
                        "VALUES (1, 'Aluno de Teste', '51999990000', '2000-06-15', NULL, " +
                        "'Contato de Teste', '51988880000', 'ACTIVE', '2026-01-10', NULL)",
            )
            close()
        }

        // Migra para a versão 2 e valida o esquema contra o arquivo 2.json.
        val db = helper.runMigrationsAndValidate(TEST_DB, 2, true)

        // O aluno continua lá.
        db.query("SELECT full_name FROM students WHERE id = 1").use { cursor ->
            assertTrue(cursor.moveToFirst())
            assertEquals("Aluno de Teste", cursor.getString(0))
        }

        // As tabelas novas existem e estão vazias.
        listOf("plans", "enrollments").forEach { table ->
            db.query("SELECT COUNT(*) FROM $table").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(0, cursor.getInt(0))
            }
        }
        db.close()
    }

    private companion object {
        const val TEST_DB = "migration-test"
    }
}