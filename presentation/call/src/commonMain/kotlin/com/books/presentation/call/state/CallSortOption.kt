package com.books.presentation.call.state

import com.books.shared.rsc.strings.StringsApp

enum class CallSortOption {
    PRIORITY,
    NAME,
    GENRE,
    ;

    fun displayName(): String = StringsApp.callSortLabel(name)
}
