package com.afresto.habittrackercompose.di

import android.content.Context
import androidx.room.Room
import com.afresto.habittrackercompose.data.local.HabitDao
import com.afresto.habittrackercompose.data.local.HabitDatabase
import com.afresto.habittrackercompose.data.repository.HabitRepositoryImpl
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.UserLocalDataSource
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.UserLocalDataSourceImpl
import com.afresto.habittrackercompose.data.retrofit_version.network.datasource.UserRepositoryImpl
import com.afresto.habittrackercompose.data.retrofit_version.network.interceptor.TokenProvider
import com.afresto.habittrackercompose.domain.repository.HabitRepository
import com.afresto.habittrackercompose.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): HabitDatabase =
        Room.databaseBuilder(ctx, HabitDatabase::class.java, HabitDatabase.DB_NAME).build()

    @Provides @Singleton
    fun provideDao(db: HabitDatabase): HabitDao = db.habitDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton
    abstract fun bindHabitRepository(impl: HabitRepositoryImpl): HabitRepository

    @Binds @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository

    @Binds @Singleton
    abstract fun bindUserLocalDataSource(impl: UserLocalDataSourceImpl): UserLocalDataSource
}

@Module
@InstallIn(SingletonComponent::class)
object AuthModule {
    @Provides @Singleton
    fun provideTokenProvider(): TokenProvider = object : TokenProvider {
        private var accessToken: String? = null
        private var refreshToken: String? = null

        override fun getAccessToken(): String? = accessToken
        override fun getRefreshToken(): String? = refreshToken
        override fun refreshToken(): String? = accessToken
        override fun saveTokens(accessToken: String, refreshToken: String) {
            this.accessToken = accessToken
            this.refreshToken = refreshToken
        }
        override fun clearTokens() {
            accessToken = null
            refreshToken = null
        }
    }
}
