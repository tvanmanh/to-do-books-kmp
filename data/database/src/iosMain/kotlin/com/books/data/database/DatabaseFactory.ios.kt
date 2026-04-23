package com.books.data.database

import androidx.room.Room
import androidx.room.RoomDatabase
import com.books.shared.constants.AppConstants
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSDocumentDirectory
import platform.Foundation.NSFileManager
import platform.Foundation.NSUserDomainMask

@OptIn(ExperimentalForeignApi::class)
actual fun getBooksDatabaseBuilder(): RoomDatabase.Builder<BooksDatabase> {
    val dbFilePath = documentDirectory() + "/${AppConstants.DATABASE_NAME}"
    return Room.databaseBuilder<BooksDatabase>(name = dbFilePath)
}

@OptIn(ExperimentalForeignApi::class)
private fun documentDirectory(): String {
    val directory = NSFileManager.defaultManager.URLForDirectory(
        directory = NSDocumentDirectory,
        inDomain = NSUserDomainMask,
        appropriateForURL = null,
        create = false,
        error = null,
    )
    return requireNotNull(directory?.path)
}
