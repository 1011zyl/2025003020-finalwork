package com.example.focustimer.data.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 任务分类实体 - 用户自定义的专注分类(如学习、运动、阅读等)
 */
@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    @ColumnInfo(name = "name")
    val name: String,

    @ColumnInfo(name = "color_hex")
    val colorHex: String = "#3F51B5",

    @ColumnInfo(name = "icon_name")
    val iconName: String = "Timer",

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
