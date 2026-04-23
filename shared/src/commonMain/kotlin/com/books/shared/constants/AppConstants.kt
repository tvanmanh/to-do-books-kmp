package com.books.shared.constants

/**
 * Shared constants that need to stay identical across Android, iOS, data, and presentation modules.
 */
object AppConstants {
    const val DATABASE_NAME = "books.db"
    const val BOOKS_BASE_URL = "https://books.local/"
    const val FIRST_PAGE = 1
    const val SYNC_BATCH_SIZE = 10
}
