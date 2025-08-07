package com.example.holacompose.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.holacompose.model.FortniteEntry

@Entity(tableName = "fortnite_items")
data class FortniteEntryEntity(
    @PrimaryKey val devName: String,
    val finalPrice: Int,
    val regularPrice: Int
) {
    fun toEntry(): FortniteEntry {
        return FortniteEntry(
            devName = devName,
            finalPrice = finalPrice,
            regularPrice = regularPrice
        )
    }

    companion object {
        fun from(entry: FortniteEntry): FortniteEntryEntity {
            return FortniteEntryEntity(
                devName = entry.devName,
                finalPrice = entry.finalPrice,
                regularPrice = entry.regularPrice
            )
        }
    }
}
