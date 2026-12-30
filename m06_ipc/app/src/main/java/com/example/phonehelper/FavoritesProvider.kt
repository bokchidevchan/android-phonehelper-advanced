package com.example.phonehelper

import android.content.ContentProvider
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent

// 다른 앱과 맞춘 약속. 주소, 열 이름, 방송 이름, 권한 이름
object FavoritesContract {
    const val AUTHORITY = "com.example.phonehelper.favorites"
    val URI: Uri = Uri.parse("content://$AUTHORITY/favorites")
    const val COLUMN_PACKAGE = "package_name"
    const val ACTION_CHANGED = "com.example.phonehelper.action.FAVORITES_CHANGED"
    const val PERMISSION = "com.example.phonehelper.permission.READ_FAVORITES"
}

// 즐겨찾기 표를 다른 앱이 조회할 수 있게 여는 창구. 읽기만 엽니다
class FavoritesProvider : ContentProvider() {
    // Provider는 Hilt가 만들지 않아서 필요한 객체를 이 통로로 꺼냅니다
    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Deps { fun favoriteDao(): FavoriteDao }

    // Application.onCreate보다 먼저 불리므로 여기서는 아무것도 꺼내지 않습니다
    override fun onCreate(): Boolean = true

    // 부른 앱을 기다리게 한 채 Binder 스레드에서 돕니다
    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?,
    ): Cursor {
        val app = requireNotNull(context).applicationContext
        val dao = EntryPointAccessors.fromApplication(app, Deps::class.java).favoriteDao()
        val cursor = MatrixCursor(arrayOf(FavoritesContract.COLUMN_PACKAGE))
        dao.getAll().forEach { cursor.addRow(arrayOf(it.packageName)) }
        return cursor
    }

    override fun getType(uri: Uri) = "vnd.android.cursor.dir/vnd.${FavoritesContract.AUTHORITY}"
    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun delete(uri: Uri, s: String?, a: Array<String>?): Int = throw UnsupportedOperationException()
    override fun update(uri: Uri, v: ContentValues?, s: String?, a: Array<String>?): Int =
        throw UnsupportedOperationException()
}

// 즐겨찾기가 바뀐 뒤에 부릅니다
fun announceFavoritesChanged(context: Context, packageName: String, favorite: Boolean) {
    // 1. Provider 주소를 지켜보는 쪽(ContentObserver)에 "다시 조회하세요"
    context.contentResolver.notifyChange(FavoritesContract.URI, null)
    // 2. 권한을 가진 앱에만 "무엇이 바뀌었다" 방송
    val intent = Intent(FavoritesContract.ACTION_CHANGED)
        .putExtra("package_name", packageName)
        .putExtra("favorite", favorite)
    context.sendBroadcast(intent, FavoritesContract.PERMISSION)
}
