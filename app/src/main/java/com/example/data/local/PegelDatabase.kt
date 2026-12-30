package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.DrinkCategory

@Database(
    entities = [DrinkEntryEntity::class, FavoriteDrinkEntity::class],
    version = 1,
    exportSchema = false
)
abstract class PegelDatabase : RoomDatabase() {
    abstract fun pegelDao(): PegelDao

    companion object {
        @Volatile
        private var INSTANCE: PegelDatabase? = null

        val defaultQuickFavorites = listOf(
            FavoriteDrinkEntity(
                name = "Bier 0,5 l",
                category = DrinkCategory.BEER.name,
                volumeMl = 500,
                alcoholPercent = 5.0,
                defaultPriceEuro = 4.50,
                isBuiltIn = true,
                sortOrder = 1
            ),
            FavoriteDrinkEntity(
                name = "Wein 0,2 l",
                category = DrinkCategory.WINE.name,
                volumeMl = 200,
                alcoholPercent = 12.0,
                defaultPriceEuro = 6.00,
                isBuiltIn = true,
                sortOrder = 2
            ),
            FavoriteDrinkEntity(
                name = "Shot 2 cl",
                category = DrinkCategory.SHOT.name,
                volumeMl = 20,
                alcoholPercent = 40.0,
                defaultPriceEuro = 3.00,
                isBuiltIn = true,
                sortOrder = 3
            ),
            FavoriteDrinkEntity(
                name = "Longdrink",
                category = DrinkCategory.LONGDRINK.name,
                volumeMl = 300,
                alcoholPercent = 10.0,
                defaultPriceEuro = 8.50,
                isBuiltIn = true,
                sortOrder = 4
            )
        )

        fun getInstance(context: Context): PegelDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PegelDatabase::class.java,
                    "pegel_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
