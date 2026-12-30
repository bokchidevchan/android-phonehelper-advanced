package com.example.phonehelper

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// "AppRepository를 달라고 하면 InstalledAppRepository를 준다"를 적는 곳
@Module
@InstallIn(SingletonComponent::class)
interface AppModule {
    @Binds
    @Singleton
    fun bindAppRepository(impl: InstalledAppRepository): AppRepository
}
