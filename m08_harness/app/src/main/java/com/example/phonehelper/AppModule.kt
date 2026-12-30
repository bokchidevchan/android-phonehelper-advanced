package com.example.phonehelper

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

// 우리가 만든 클래스는 @Binds로 "이 약속에는 이 구현"만 적습니다
@Module
@InstallIn(SingletonComponent::class)
interface AppModule {
    @Binds @Singleton
    fun bindAppRepository(impl: InstalledAppRepository): AppRepository

    @Binds @Singleton
    fun bindFavorites(impl: RoomFavoritesRepository): FavoritesRepository

    @Binds @Singleton
    fun bindSettings(impl: DataStoreSettingsRepository): SettingsRepository
}

// 라이브러리가 만드는 객체는 생성자에 @Inject를 붙일 수 없어 @Provides로 만드는 법을 적습니다
@Module
@InstallIn(SingletonComponent::class)
object ProvideModule {
    @Provides @Singleton
    fun database(@ApplicationContext context: Context): HelperDatabase =
        Room.databaseBuilder(context, HelperDatabase::class.java, "helper.db").build()

    @Provides @Singleton
    fun tickHub(): TickHub = TickHub(CoroutineScope(SupervisorJob() + Dispatchers.Main))

    @Provides
    fun favoriteDao(db: HelperDatabase): FavoriteDao = db.favoriteDao()
}
