package com.hrv.collectionvault.core.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // NOVO:
        // Adiciona a coluna imageUri na tabela existente.
        // Como ela pode ser NULL, não precisamos definir valor padrão.
        db.execSQL(
            "ALTER TABLE collectible_items ADD COLUMN imageUri TEXT"
        )
    }
}