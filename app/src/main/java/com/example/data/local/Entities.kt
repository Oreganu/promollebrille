package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.DrinkCategory
import com.example.data.DrinkEntry
import com.example.data.FavoriteDrink
import com.example.data.StomachState

@Entity(tableName = "drink_entries")
data class DrinkEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val volumeMl: Int,
    val alcoholPercent: Double,
    val priceEuro: Double,
    val timestampMillis: Long,
    val stomachState: String
) {
    fun toDomain(): DrinkEntry = DrinkEntry(
        id = id,
        name = name,
        category = DrinkCategory.entries.find { it.name == category } ?: DrinkCategory.OTHER,
        volumeMl = volumeMl,
        alcoholPercent = alcoholPercent,
        priceEuro = priceEuro,
        timestampMillis = timestampMillis,
        stomachState = StomachState.entries.find { it.name == stomachState } ?: StomachState.NORMAL
    )
}

fun DrinkEntry.toEntity(): DrinkEntryEntity = DrinkEntryEntity(
    id = id,
    name = name,
    category = category.name,
    volumeMl = volumeMl,
    alcoholPercent = alcoholPercent,
    priceEuro = priceEuro,
    timestampMillis = timestampMillis,
    stomachState = stomachState.name
)

@Entity(tableName = "favorite_drinks")
data class FavoriteDrinkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val category: String,
    val volumeMl: Int,
    val alcoholPercent: Double,
    val defaultPriceEuro: Double,
    val isBuiltIn: Boolean = false,
    val sortOrder: Int = 100
) {
    fun toDomain(): FavoriteDrink = FavoriteDrink(
        id = id,
        name = name,
        category = DrinkCategory.entries.find { it.name == category } ?: DrinkCategory.OTHER,
        volumeMl = volumeMl,
        alcoholPercent = alcoholPercent,
        defaultPriceEuro = defaultPriceEuro,
        isBuiltIn = isBuiltIn,
        sortOrder = sortOrder
    )
}

fun FavoriteDrink.toEntity(): FavoriteDrinkEntity = FavoriteDrinkEntity(
    id = id,
    name = name,
    category = category.name,
    volumeMl = volumeMl,
    alcoholPercent = alcoholPercent,
    defaultPriceEuro = defaultPriceEuro,
    isBuiltIn = isBuiltIn,
    sortOrder = sortOrder
)
