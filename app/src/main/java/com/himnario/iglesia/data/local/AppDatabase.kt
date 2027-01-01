package com.himnario.iglesia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.himnario.iglesia.data.local.dao.ChurchDao
import com.himnario.iglesia.data.local.dao.HymnDao
import com.himnario.iglesia.data.local.entity.ChurchEntity
import com.himnario.iglesia.data.local.entity.HymnEntity

@Database(
    entities = [ChurchEntity::class, HymnEntity::class],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun churchDao(): ChurchDao
    abstract fun hymnDao(): HymnDao

    companion object {
        private const val DB_NAME = "himnario.db"

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                ).build().also { instance = it }
            }
    }
}
