package com.yurifarias.ctbrothers.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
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
class PlanDaoTest {

    private lateinit var database: AppDatabase
    private lateinit var dao: PlanDao

    // Antes de cada teste, cria um banco novo e vazio, só na memória.
    @Before
    fun createDatabase() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).build()
        dao = database.planDao()
    }

    @After
    fun closeDatabase() {
        database.close()
    }

    // Plano fictício; os testes mudam só o que importa para eles.
    private fun newPlan(name: String = "Plano de Teste", isActive: Boolean = true) = PlanEntity(
        name = name,
        priceInCents = 15_000L,
        billingMonths = 1,
        modalities = "MMA,BOXING",
        isActive = isActive,
    )

    @Test
    fun inserirDevolveIdGeradoEPermiteBuscarPorId() = runBlocking<Unit> {
        val id = dao.insert(newPlan())

        val saved = dao.getById(id)

        assertNotNull(saved)
        assertEquals(id, saved!!.id)
        assertEquals(15_000L, saved.priceInCents)
        assertEquals("MMA,BOXING", saved.modalities)
    }

    @Test
    fun buscarPorIdInexistenteDevolveNulo() = runBlocking<Unit> {
        assertNull(dao.getById(999))
    }

    @Test
    fun atualizarPermiteDesativarOPlano() = runBlocking<Unit> {
        val id = dao.insert(newPlan())
        val saved = dao.getById(id)!!

        dao.update(saved.copy(isActive = false))

        assertEquals(false, dao.getById(id)!!.isActive)
    }

    @Test
    fun listaCompletaMostraAtivosPrimeiroDepoisOrdemAlfabetica() = runBlocking<Unit> {
        dao.insert(newPlan("Zeta"))
        dao.insert(newPlan("alfa", isActive = false))
        dao.insert(newPlan("Beta"))

        val names = dao.observeAll().first().map { it.name }

        assertEquals(listOf("Beta", "Zeta", "alfa"), names)
    }

    @Test
    fun listaDeAtivosNaoMostraPlanosDesativados() = runBlocking<Unit> {
        dao.insert(newPlan("Ativo"))
        dao.insert(newPlan("Desativado", isActive = false))

        val names = dao.observeActive().first().map { it.name }

        assertEquals(listOf("Ativo"), names)
    }
}