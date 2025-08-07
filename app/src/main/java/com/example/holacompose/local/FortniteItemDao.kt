package com.example.holacompose.local

import androidx.room.*

@Dao
interface FortniteItemDao {
    @Query("SELECT * FROM fortnite_items")
    suspend fun getAll(): List<FortniteEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(items: List<FortniteEntryEntity>)

    @Query("DELETE FROM fortnite_items")
    suspend fun clear()
}
