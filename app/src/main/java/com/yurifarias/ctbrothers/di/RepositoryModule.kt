package com.yurifarias.ctbrothers.di

import com.yurifarias.ctbrothers.data.local.RoomTransactionRunner
import com.yurifarias.ctbrothers.data.local.TransactionRunner
import com.yurifarias.ctbrothers.data.repository.EnrollmentRepositoryImpl
import com.yurifarias.ctbrothers.data.repository.PlanRepositoryImpl
import com.yurifarias.ctbrothers.data.repository.StudentRepositoryImpl
import com.yurifarias.ctbrothers.domain.repository.EnrollmentRepository
import com.yurifarias.ctbrothers.domain.repository.PlanRepository
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Diz ao Hilt qual implementação usar quando alguém pedir cada interface. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindStudentRepository(impl: StudentRepositoryImpl): StudentRepository

    @Binds
    @Singleton
    abstract fun bindPlanRepository(impl: PlanRepositoryImpl): PlanRepository

    @Binds
    @Singleton
    abstract fun bindEnrollmentRepository(impl: EnrollmentRepositoryImpl): EnrollmentRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRunner(impl: RoomTransactionRunner): TransactionRunner
}