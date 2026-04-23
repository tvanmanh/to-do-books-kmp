package com.books.navigation

sealed class BooksRoute(val route: String) {
    data object Home : BooksRoute("home")
    data object Call : BooksRoute("call")
    data object Buy : BooksRoute("buy")
    data object BuyDetail : BooksRoute("buy/{bookId}") {
        fun create(bookId: String) = "buy/$bookId"
    }
    data object Sell : BooksRoute("sell")
    data object Sync : BooksRoute("sync")
}
