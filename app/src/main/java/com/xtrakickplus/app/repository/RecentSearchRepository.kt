package com.xtrakickplus.app.repository

import com.xtrakickplus.app.db.RecentSearchDao
import com.xtrakickplus.app.model.ui.RecentSearch
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.map
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecentSearchRepository @Inject constructor(
    private val recentSearchDao: RecentSearchDao,
) {

    fun loadRecentSearchFlow(type: String) = recentSearchDao.getAllFlow(type).map { items ->
        items.distinctBy { it.query.trim().lowercase(Locale.ROOT) }
    }

    suspend fun save(item: RecentSearch) = withContext(Dispatchers.IO) {
        recentSearchDao.ensureMaxSizeAndInsert(item)
    }

    suspend fun delete(item: RecentSearch) = withContext(Dispatchers.IO) {
        recentSearchDao.deleteMatching(item.query, item.type)
    }

    suspend fun deleteAll() = withContext(Dispatchers.IO) {
        recentSearchDao.deleteAll()
    }
}
