package com.localreading.app.data.local.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "check_ins")
data class CheckInEntity(
    @PrimaryKey
    val id: String,
    val date: String,          // 格式：yyyy-MM-dd
    val checkInAt: Long        // 打卡时间戳
)
