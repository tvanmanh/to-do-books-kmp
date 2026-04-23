package com.books.data.database

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import com.books.shared.constants.AppConstants

private object AndroidDatabaseContext {
    var appContext: Context? = null
}

fun initializeBooksDatabaseContext(context: Context) {
    AndroidDatabaseContext.appContext = context.applicationContext
}

actual fun getBooksDatabaseBuilder(): RoomDatabase.Builder<BooksDatabase> {
    val appContext = requireNotNull(AndroidDatabaseContext.appContext)
    val dbFile = appContext.getDatabasePath(AppConstants.DATABASE_NAME)
    return Room.databaseBuilder<BooksDatabase>(
        context = appContext,
        name = dbFile.absolutePath,
    )
}
