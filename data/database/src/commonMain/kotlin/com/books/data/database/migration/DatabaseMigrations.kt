package com.books.data.database.migration

import androidx.room.migration.AutoMigrationSpec
import androidx.room.migration.Migration

/**
 * Base Room auto-migration spec kept as a template for future schema upgrades.
 *
 * Add concrete subclasses or rename this spec when Room needs extra guidance for
 * table/column rename and delete operations that cannot be inferred from the
 * exported schema alone.
 */
open class DatabaseAutoMigrationSpec : AutoMigrationSpec

/**
 * Central registry for manual Room migrations.
 *
 * Auto migrations should be declared on [com.books.data.database.BooksDatabase]
 * with `@AutoMigration` entries, while manual migrations that need explicit SQL
 * should be added here and returned from [all]. Keeping the list centralized
 * ensures Android and iOS database builders apply the same migration path.
 */
object DatabaseMigrations {
    /** Returns every manual migration required between released schema versions. */
    fun all(): Array<Migration> = emptyArray()
}
