package com.books.shared.utils

/**
 * Returns a new set with [item] removed when it already exists, or added when it is absent.
 *
 * This keeps selection-style UI updates immutable and readable from presentation modules.
 */
fun <T> Set<T>.toggleItem(item: T): Set<T> = if (item in this) this - item else this + item
