package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM app_entity")
    fun getAllMetadata(): Flow<List<AppEntity>>

    @Query("SELECT * FROM app_entity")
    suspend fun getAllMetadataList(): List<AppEntity>

    @Query("SELECT * FROM app_entity WHERE packageName = :packageName")
    suspend fun getMetadata(packageName: String): AppEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(metadata: AppEntity)

    @Query("UPDATE app_entity SET isHidden = :hidden WHERE packageName = :packageName")
    suspend fun setHidden(packageName: String, hidden: Boolean)

    @Query("UPDATE app_entity SET customBannerPath = :bannerPath WHERE packageName = :packageName")
    suspend fun setCustomBanner(packageName: String, bannerPath: String?)

    @Query("UPDATE app_entity SET category = :category WHERE packageName = :packageName")
    suspend fun setCategory(packageName: String, category: String?)

    @Query("UPDATE app_entity SET customTitle = :customTitle WHERE packageName = :packageName")
    suspend fun setCustomTitle(packageName: String, customTitle: String?)

    @Query("UPDATE app_entity SET category = :newCategory WHERE category = :oldCategory")
    suspend fun renameCategory(oldCategory: String, newCategory: String)

    @Query("UPDATE app_entity SET fastLaunchKey = :key WHERE packageName = :packageName")
    suspend fun setFastLaunchKey(packageName: String, key: Int?)

    @Query("UPDATE app_entity SET fastLaunchKey = NULL WHERE fastLaunchKey = :key")
    suspend fun clearFastLaunchKey(key: Int)

    @Query("UPDATE app_entity SET launchCount = launchCount + 1, lastLaunchedTime = :timestamp WHERE packageName = :packageName")
    suspend fun incrementLaunchStats(packageName: String, timestamp: Long)

    @Query("UPDATE app_entity SET displayOrder = :displayOrder WHERE packageName = :packageName")
    suspend fun setDisplayOrder(packageName: String, displayOrder: Int)

    @Query("UPDATE app_entity SET launchCount = 0, lastLaunchedTime = 0")
    suspend fun resetAllLaunchStats()

    @Query("UPDATE app_entity SET isGuestApproved = :approved WHERE packageName = :packageName")
    suspend fun setGuestApproved(packageName: String, approved: Boolean)

    @Query("UPDATE app_entity SET shortcutUrl = :url WHERE packageName = :packageName")
    suspend fun setShortcutUrl(packageName: String, url: String?)

    @Query("DELETE FROM app_entity WHERE packageName = :packageName")
    suspend fun delete(packageName: String)

    @Query("DELETE FROM app_entity")
    suspend fun clearAll()
}
