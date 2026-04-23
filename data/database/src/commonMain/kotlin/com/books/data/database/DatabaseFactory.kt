package com.books.data.database

import androidx.room.RoomDatabase

expect fun getBooksDatabaseBuilder(): RoomDatabase.Builder<BooksDatabase>
