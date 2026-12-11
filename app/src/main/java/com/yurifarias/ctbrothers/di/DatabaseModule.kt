package com.yurifarias.ctbrothers.di

import android.content.Context
import androidx.room.Room
import com.yurifarias.ctbrothers.data.local.AppDatabase
import com.yurifarias.ctbrothers.data.local.EnrollmentDao
import com.yurifarias.ctbrothers.data.local.PlanDao
import com.yurifarias.ctbrothers.data.local.StudentDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/** Ensina o Hilt a criar o banco de dados e os DAOs. */
@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    // Singleton: existe uma única instância do banco durante todo o app.
    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, AppDatabase.DATABASE_NAME)
            .build()

    @Provides
    fun provideStudentDao(database: AppDatabase): StudentDao = database.studentDao()

    @Provides
    fun providePlanDao(database: AppDatabase): PlanDao = database.planDao()

    @Provides
    fun provideEnrollmentDao(database: AppDatabase): EnrollmentDao = database.enrollmentDao()
}