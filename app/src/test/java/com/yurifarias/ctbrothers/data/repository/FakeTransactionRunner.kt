package com.yurifarias.ctbrothers.data.repository

import com.yurifarias.ctbrothers.data.local.TransactionRunner

/** Versão de teste: só executa o bloco e conta quantas transações foram abertas. */
class FakeTransactionRunner : TransactionRunner {

    var runCount = 0
        private set

    override suspend fun <T> inTransaction(block: suspend () -> T): T {
        runCount++
        return block()
    }
}