package com.sap.codelab.repository

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.sap.codelab.model.Memo

/**
 * That database that is used to store information.
 */
@Database(entities = [Memo::class], version = 3, exportSchema = false)
internal abstract class Database : RoomDatabase() {

    companion object {
        // Migration from version 1 to 2
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                // Create new table with final schema
                db.execSQL(
                    """
                CREATE TABLE memo_new (
                    id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    title TEXT NOT NULL,
                    description TEXT NOT NULL,
                    reminderDate INTEGER NOT NULL,
                    reminderLatitude REAL,
                    reminderLongitude REAL,
                    locationName TEXT,
                    isDone INTEGER NOT NULL DEFAULT 0
                )
            """
                )

                // Copy data from version 1 table to new table with proper type conversion
                db.execSQL(
                    """
                INSERT INTO memo_new SELECT 
                    id, title, description, reminderDate, 
                    CAST(reminderLatitude as REAL), 
                    CAST(reminderLongitude as REAL),
                    NULL as locationName,
                    isDone 
                FROM memo
            """
                )

                // Replace old table
                db.execSQL("DROP TABLE memo")
                db.execSQL("ALTER TABLE memo_new RENAME TO memo")
            }
        }

    }

    abstract fun getMemoDao(): MemoDao
}