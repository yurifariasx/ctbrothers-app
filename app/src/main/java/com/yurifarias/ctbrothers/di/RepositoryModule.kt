package com.yurifarias.ctbrothers.di

import com.yurifarias.ctbrothers.data.repository.StudentRepositoryImpl
import com.yurifarias.ctbrothers.domain.repository.StudentRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Inject
import javax.inject.Singleton

/** Diz ao Hilt qual implementação usar quando alguém pedir um [StudentRepository]. */
@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Inject
    lateinit var studentRepository: StudentRepository
    @Binds
    @Singleton
    abstract fun bindStudentRepository(impl: StudentRepositoryImpl): StudentRepository
}