package com.books.shared.utils

import com.books.shared.rsc.strings.StringsApp

/**
 * Converts a raw search query into the standard user-facing search summary label.
 */
fun String.toSearchSummaryLabel(): String = StringsApp.searchSummary(this)
