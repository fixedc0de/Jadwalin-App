package com.oxygen.jadwalin.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.categoryDataStore: DataStore<Preferences> by preferencesDataStore(name = "category_prefs")

data class CategoryItem(
    val name: String,
    val colorHex: String,
    val isDefault: Boolean = false
)

class CategoryPreferences(private val context: Context) {

    companion object {
        private val CATEGORIES_KEY = stringPreferencesKey("custom_categories")

        val DEFAULT_CATEGORIES = listOf(
            CategoryItem("Kuliah", "#6366F1", isDefault = true),
            CategoryItem("Sekolah", "#0EA5E9", isDefault = true),
            CategoryItem("Kerja", "#F59E0B", isDefault = true),
            CategoryItem("Pribadi", "#10B981", isDefault = true)
        )
    }

    // Mengambil semua kategori (Default + Custom dari DataStore)
    val categoriesFlow: Flow<List<CategoryItem>> = context.categoryDataStore.data.map { prefs ->
        val raw = prefs[CATEGORIES_KEY] ?: ""
        if (raw.isEmpty()) {
            DEFAULT_CATEGORIES
        } else {
            val customList = raw.split(";").mapNotNull { entry ->
                val parts = entry.split("|")
                if (parts.size == 2) {
                    CategoryItem(name = parts[0], colorHex = parts[1], isDefault = false)
                } else null
            }
            DEFAULT_CATEGORIES + customList
        }
    }

    // Menambah Kategori Kustom Baru
    suspend fun addCategory(name: String, colorHex: String) {
        context.categoryDataStore.edit { prefs ->
            val currentRaw = prefs[CATEGORIES_KEY] ?: ""
            val currentList = if (currentRaw.isEmpty()) emptyList() else currentRaw.split(";")
            val newEntry = "${name.trim()}|${colorHex.trim()}"
            
            // Hindari duplikasi nama kategori
            val updatedList = currentList.filterNot { it.startsWith("${name.trim()}|") } + newEntry
            prefs[CATEGORIES_KEY] = updatedList.joinToString(";")
        }
    }

    // Menghapus Kategori Kustom
    suspend fun deleteCategory(name: String) {
        context.categoryDataStore.edit { prefs ->
            val currentRaw = prefs[CATEGORIES_KEY] ?: ""
            if (currentRaw.isNotEmpty()) {
                val updatedList = currentRaw.split(";").filterNot { entry ->
                    entry.startsWith("${name.trim()}|")
                }
                prefs[CATEGORIES_KEY] = updatedList.joinToString(";")
            }
        }
    }
}
