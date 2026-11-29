package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "lock_setups")
data class SetupEntity(
  @PrimaryKey val id: String,
  val name: String,
  val isFavorite: Boolean,
  val updatedAt: Long,
  val setupJson: String
)
