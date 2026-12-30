package com.example.phonehelper

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

// 표 한 줄
@Entity(tableName = "favorites")
data class FavoriteEntity(@PrimaryKey val packageName: String)

@Dao
interface FavoriteDao {
    // Flow를 돌려주면 favorites 표가 바뀔 때마다 새 목록이 다시 나옵니다
    @Query("SELECT * FROM favorites")
    fun observeAll(): Flow<List<FavoriteEntity>>

    // Provider가 Binder 스레드에서 바로 부르는 함수라 suspend가 아닙니다
    @Query("SELECT * FROM favorites")
    fun getAll(): List<FavoriteEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE packageName = :packageName")
    suspend fun delete(packageName: String)
}

@Database(entities = [FavoriteEntity::class], version = 1, exportSchema = false)
abstract class HelperDatabase : RoomDatabase() {
    abstract fun favoriteDao(): FavoriteDao
}

interface FavoritesRepository {
    val favorites: Flow<Set<String>>
    suspend fun setFavorite(packageName: String, favorite: Boolean)
}

class RoomFavoritesRepository @Inject constructor(
    private val dao: FavoriteDao,
    @ApplicationContext private val context: Context,
) : FavoritesRepository {
    override val favorites: Flow<Set<String>> =
        dao.observeAll().map { list -> list.map { it.packageName }.toSet() }

    override suspend fun setFavorite(packageName: String, favorite: Boolean) {
        if (favorite) dao.insert(FavoriteEntity(packageName)) else dao.delete(packageName)
        announceFavoritesChanged(context, packageName, favorite)
    }
}
