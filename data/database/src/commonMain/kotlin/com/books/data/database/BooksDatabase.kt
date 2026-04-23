package com.books.data.database

import androidx.room.AutoMigration
import androidx.room.ConstructedBy
import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.RoomDatabaseConstructor
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import com.books.data.database.dao.SellBookDao
import com.books.data.database.dao.SyncStateDao
import com.books.data.database.dao.WishlistDao
import com.books.data.database.entity.SellBookEntity
import com.books.data.database.entity.SyncStateEntity
import com.books.data.database.entity.WishlistEntity
import com.books.data.database.migration.DatabaseAutoMigrationSpec
import com.books.data.database.migration.DatabaseMigrations
import kotlinx.coroutines.Dispatchers

/** Root Room database for local BOOKS persistence. */
@Database(
    entities = [WishlistEntity::class, SellBookEntity::class, SyncStateEntity::class],
    autoMigrations = [
        // Add future generated auto migrations here, for example:
        // AutoMigration(from = 1, to = 2, spec = DatabaseAutoMigrationSpec::class),
    ],
    version = 1,
    exportSchema = true,
)
@ConstructedBy(BooksDatabaseConstructor::class)
abstract class BooksDatabase : RoomDatabase() {
    abstract fun wishlistDao(): WishlistDao
    abstract fun sellBookDao(): SellBookDao
    abstract fun syncStateDao(): SyncStateDao
}

@Suppress("KotlinNoActualForExpect")
expect object BooksDatabaseConstructor : RoomDatabaseConstructor<BooksDatabase> {
    override fun initialize(): BooksDatabase
}

fun buildBooksDatabase(builder: RoomDatabase.Builder<BooksDatabase>): BooksDatabase {
    return builder
        .setDriver(BundledSQLiteDriver())
        .setQueryCoroutineContext(Dispatchers.Default)
        .addMigrations(*DatabaseMigrations.all())
        .build()
}
