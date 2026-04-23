package com.books.data.database

import android.content.Context
import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.books.data.database.dao.SellBookDao
import com.books.data.database.dao.SyncStateDao
import com.books.data.database.dao.WishlistDao
import com.books.data.database.entity.SellBookEntity
import com.books.data.database.entity.SyncStateEntity
import com.books.data.database.entity.WishlistEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Verifies the Room DAO persists wishlist, sell listing, and sync state records correctly.
 */
@RunWith(AndroidJUnit4::class)
class BooksDaoTest {
    private lateinit var database: BooksDatabase
    private lateinit var wishlistDao: WishlistDao
    private lateinit var sellBookDao: SellBookDao
    private lateinit var syncStateDao: SyncStateDao

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext.applicationContext as Context
        database = Room.inMemoryDatabaseBuilder(context, BooksDatabase::class.java).build()
        wishlistDao = database.wishlistDao()
        sellBookDao = database.sellBookDao()
        syncStateDao = database.syncStateDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    // Inserting a wishlist row should make it observable through the wishlist flow.
    fun insertsWishlistEntry() = runBlocking {
        wishlistDao.upsertWishlist(WishlistEntity(id = "1", synced = false))
        assertEquals(1, wishlistDao.observeWishlist().first().size)
    }

    @Test
    // Upserting a sell book should persist the listing and expose it from the sell flow.
    fun upsertsSellBook() = runBlocking {
        sellBookDao.upsertSellBook(SellBookEntity("1", "Book", "Author", "Good", 10.0, "", 1L, true))
        assertEquals("Book", sellBookDao.observeSellBooks().first().first().title)
    }

    @Test
    // Saving sync state should persist the latest status row for downstream observers.
    fun savesSyncState() = runBlocking {
        syncStateDao.saveSyncState(SyncStateEntity(lastSyncAt = 4L, status = "SUCCESS"))
        assertEquals("SUCCESS", syncStateDao.observeSyncState().first()?.status)
    }
}
