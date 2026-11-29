package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "custom_stickers")
data class CustomStickerEntity(
  @PrimaryKey val id: String,
  val name: String,
  val imagePath: String,
  val createdAt: Long
)
