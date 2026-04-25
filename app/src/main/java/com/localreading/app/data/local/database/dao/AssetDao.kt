package com.localreading.app.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.localreading.app.data.local.database.entity.AssetEntity

@Dao
interface AssetDao {
    @Query("SELECT * FROM assets WHERE lessonId = :lessonId ORDER BY sortOrder ASC, fileName ASC")
    suspend fun getAssetsByLesson(lessonId: String): List<AssetEntity>

    @Query("SELECT * FROM assets WHERE lessonId = :lessonId AND assetType = :assetType ORDER BY sortOrder ASC, fileName ASC")
    suspend fun getAssetsByType(lessonId: String, assetType: String): List<AssetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssets(assets: List<AssetEntity>)

    @Query("DELETE FROM assets WHERE lessonId = :lessonId")
    suspend fun deleteAssetsByLesson(lessonId: String)
}
