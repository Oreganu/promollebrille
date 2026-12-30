package com.example.data

import com.example.data.local.PegelDao
import com.example.data.local.PegelDatabase
import com.example.data.local.UserPreferencesDataStore
import com.example.data.local.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PegelRepository(
    private val dao: PegelDao,
    private val preferences: UserPreferencesDataStore
) {
    val allDrinks: Flow<List<DrinkEntry>> = dao.observeAllDrinks().map { list ->
        list.map { it.toDomain() }
    }

    val allFavorites: Flow<List<FavoriteDrink>> = dao.observeAllFavorites().map { list ->
        list.map { it.toDomain() }
    }

    val userProfile: Flow<UserProfile> = preferences.userProfile

    suspend fun ensureDefaultFavorites() {
        if (dao.countFavorites() == 0) {
            dao.insertFavorites(PegelDatabase.defaultQuickFavorites)
        }
    }

    suspend fun addDrink(drink: DrinkEntry): Long = dao.insertDrink(drink.toEntity())

    suspend fun updateDrink(drink: DrinkEntry) = dao.updateDrink(drink.toEntity())

    suspend fun deleteDrinkById(id: Long) = dao.deleteDrinkById(id)

    suspend fun deleteAllDrinks() = dao.deleteAllDrinks()

    suspend fun addFavorite(favorite: FavoriteDrink): Long = dao.insertFavorite(favorite.toEntity())

    suspend fun updateFavorite(favorite: FavoriteDrink) = dao.updateFavorite(favorite.toEntity())

    suspend fun deleteFavoriteById(id: Long) = dao.deleteFavoriteById(id)

    suspend fun updateProfile(transform: (UserProfile) -> UserProfile) {
        preferences.updateProfile(transform)
    }
}
