package com.example.focustimer.data.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.focustimer.data.dao.CategoryDao
import com.example.focustimer.data.dao.FocusSessionDao
import com.example.focustimer.data.entity.CategoryEntity
import com.example.focustimer.data.entity.FocusSessionEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [FocusSessionEntity::class, CategoryEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun focusSessionDao(): FocusSessionDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "focus_timer_database"
                )
                    .fallbackToDestructiveMigration()
                    .addCallback(AppDatabaseCallback(scope))
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDefaultCategories(database.categoryDao())
                }
            }
        }

        suspend fun populateDefaultCategories(categoryDao: CategoryDao) {
            val defaultCategories = listOf(
                CategoryEntity(name = "学习", colorHex = "#3F51B5", iconName = "Book"),
                CategoryEntity(name = "工作", colorHex = "#F44336", iconName = "Work"),
                CategoryEntity(name = "运动", colorHex = "#4CAF50", iconName = "Fitness"),
                CategoryEntity(name = "阅读", colorHex = "#FF9800", iconName = "MenuBook"),
                CategoryEntity(name = "创作", colorHex = "#9C27B0", iconName = "Create")
            )
            defaultCategories.forEach { categoryDao.insertCategory(it) }
        }
    }
}
