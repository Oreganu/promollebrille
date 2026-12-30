package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface PegelDao {
    @Query("SELECT * FROM drink_entries ORDER BY timestampMillis DESC")
    fun observeAllDrinks(): Flow<List<DrinkEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDrink(entity: DrinkEntryEntity): Long

    @Update
    suspend fun updateDrink(entity: DrinkEntryEntity)

    @Query("DELETE FROM drink_entries WHERE id = :id")
    suspend fun deleteDrinkById(id: Long)

    @Query("DELETE FROM drink_entries")
    suspend fun deleteAllDrinks()

    @Query("SELECT * FROM favorite_drinks ORDER BY isBuiltIn DESC, sortOrder ASC, name ASC")
    fun observeAllFavorites(): Flow<List<FavoriteDrinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(entity: FavoriteDrinkEntity): Long

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorites(entities: List<FavoriteDrinkEntity>)

    @Update
    suspend fun updateFavorite(entity: FavoriteDrinkEntity)

    @Query("DELETE FROM favorite_drinks WHERE id = :id")
    suspend fun deleteFavoriteById(id: Long)

    @Query("SELECT COUNT(*) FROM favorite_drinks")
    suspend fun countFavorites(): Int
}
