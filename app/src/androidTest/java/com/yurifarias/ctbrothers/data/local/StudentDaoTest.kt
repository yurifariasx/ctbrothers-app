package com.yurifarias.ctbrothers.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import java.time.LocalDate
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class StudentDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: StudentDao

    // Antes de cada teste, cria um banco novo e vazio, só na memória.
    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.studentDao()
    }

    // Depois de cada teste, fecha o banco (os dados somem com ele).
    @After
    fun closeDatabase() {
        database.close()
    }

    // Aluno fictício; os testes mudam só o que importa para eles.
    private fun newStudent(fullName: String = "Aluno de Teste") = StudentEntity(
        fullName = fullName,
        phone = "51999990000",
        birthDate = LocalDate.of(2000, 6, 15),
        email = null,
        emergencyContactName = "Contato de Teste",
        emergencyContactPhone = "51988880000",
        status = "ACTIVE",
        joinedAt = LocalDate.of(2026, 1, 10),
        notes = null,
    )

    @Test
    fun inserirDevolveIdGeradoEPermiteBuscarPorId() = runBlocking {
        val id = dao.insert(newStudent())

        val saved = dao.getById(id)

        assertNotNull(saved)
        assertEquals(id, saved!!.id)
        assertEquals("Aluno de Teste", saved.fullName)
        // Confere que a data sobreviveu à ida e volta pelo conversor.
        assertEquals(LocalDate.of(2000, 6, 15), saved.birthDate)
    }

    @Test
    fun buscarPorIdInexistenteDevolveNulo() = runBlocking {
        assertNull(dao.getById(999))
    }

    @Test
    fun atualizarAlteraOsDadosDoAluno() = runBlocking {
        val id = dao.insert(newStudent())
        val saved = dao.getById(id)!!

        dao.update(saved.copy(fullName = "Nome Corrigido", status = "FROZEN"))

        val updated = dao.getById(id)!!
        assertEquals("Nome Corrigido", updated.fullName)
        assertEquals("FROZEN", updated.status)
    }

    @Test
    fun apagarRemoveOAluno() = runBlocking {
        val id = dao.insert(newStudent())

        dao.deleteById(id)

        assertNull(dao.getById(id))
    }

    @Test
    fun listaVemEmOrdemAlfabeticaSemDiferenciarMaiusculas() = runBlocking {
        dao.insert(newStudent("carlos"))
        dao.insert(newStudent("Ana"))
        dao.insert(newStudent("bruno"))

        val names = dao.observeAll().first().map { it.fullName }

        assertEquals(listOf("Ana", "bruno", "carlos"), names)
    }

    @Test
    fun buscaEncontraAlunosPeloTrechoDoNome() = runBlocking {
        dao.insert(newStudent("Ana Souza"))
        dao.insert(newStudent("Joana Lima"))
        dao.insert(newStudent("Carlos Pereira"))

        val result = dao.search("ana").first().map { it.fullName }

        assertEquals(listOf("Ana Souza", "Joana Lima"), result)
    }
}