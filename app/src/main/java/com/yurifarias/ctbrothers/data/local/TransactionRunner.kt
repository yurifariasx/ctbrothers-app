package com.yurifarias.ctbrothers.data.local

import androidx.room.withTransaction
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Executa um bloco como uma transação: ou tudo dentro dele é gravado, ou nada é.
 * Existe como interface para os testes poderem usar uma versão sem banco.
 */
interface TransactionRunner {
    suspend fun <T> inTransaction(block: suspend () -> T): T
}

/** Versão real, que usa a transação do Room. */
@Singleton
class RoomTransactionRunner @Inject constructor(
    private val database: AppDatabase,
) : TransactionRunner {

    override suspend fun <T> inTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }
}