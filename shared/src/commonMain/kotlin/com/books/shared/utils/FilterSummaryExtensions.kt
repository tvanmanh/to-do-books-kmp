package com.books.shared.utils

import com.books.shared.rsc.strings.StringsApp

/**
 * Converts a raw filter query into the standard user-facing filter summary label.
 */
fun String.toFilterSummaryLabel(): String = StringsApp.filterSummary(this)
