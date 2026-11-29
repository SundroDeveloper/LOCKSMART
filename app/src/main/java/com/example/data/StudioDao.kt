package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface StudioDao {
  @Query("SELECT * FROM lock_setups ORDER BY isFavorite DESC, updatedAt DESC")
  fun observeSetups(): Flow<List<SetupEntity>>

  @Query("SELECT COUNT(*) FROM lock_setups")
  suspend fun countSetups(): Int

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertSetup(entity: SetupEntity)

  @Query("DELETE FROM lock_setups WHERE id = :id")
  suspend fun deleteSetup(id: String)

  @Query("SELECT * FROM custom_stickers ORDER BY createdAt DESC")
  fun observeCustomStickers(): Flow<List<CustomStickerEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun upsertCustomSticker(entity: CustomStickerEntity)

  @Query("DELETE FROM custom_stickers WHERE id = :id")
  suspend fun deleteCustomSticker(id: String)
}
