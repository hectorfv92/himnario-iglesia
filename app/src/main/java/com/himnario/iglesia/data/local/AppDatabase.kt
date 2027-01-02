package com.himnario.iglesia.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.himnario.iglesia.data.local.dao.ChurchDao
import com.himnario.iglesia.data.local.dao.HymnDao
import com.himnario.iglesia.data.local.dao.WorshipServiceDao
import com.himnario.iglesia.data.local.entity.ChurchEntity
import com.himnario.iglesia.data.local.entity.HymnEntity
import com.himnario.iglesia.data.local.entity.WorshipServiceEntity
import com.himnario.iglesia.data.local.entity.WorshipServiceHymnEntity

@Database(
    entities = [
        ChurchEntity::class,
        HymnEntity::class,
        WorshipServiceEntity::class,
        WorshipServiceHymnEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun churchDao(): ChurchDao
    abstract fun hymnDao(): HymnDao
    abstract fun worshipServiceDao(): WorshipServiceDao

    companion object {
        private const val DB_NAME = "himnario.db"

        /** Agrega las tablas de cultos y su orden de himnos sin borrar los datos existentes. */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `worship_services` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`churchId` INTEGER NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`startsAt` INTEGER NOT NULL, " +
                        "`createdAt` INTEGER NOT NULL, " +
                        "`updatedAt` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`churchId`) REFERENCES `churches`(`id`) ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_worship_services_churchId` " +
                        "ON `worship_services` (`churchId`)"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `worship_service_hymns` (" +
                        "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                        "`serviceId` INTEGER NOT NULL, " +
                        "`hymnId` INTEGER NOT NULL, " +
                        "`position` INTEGER NOT NULL, " +
                        "FOREIGN KEY(`serviceId`) REFERENCES `worship_services`(`id`) ON DELETE CASCADE , " +
                        "FOREIGN KEY(`hymnId`) REFERENCES `hymns`(`id`) ON DELETE CASCADE )"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_worship_service_hymns_serviceId` " +
                        "ON `worship_service_hymns` (`serviceId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_worship_service_hymns_hymnId` " +
                        "ON `worship_service_hymns` (`hymnId`)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_worship_service_hymns_serviceId_hymnId` " +
                        "ON `worship_service_hymns` (`serviceId`, `hymnId`)"
                )
            }
        }

        @Volatile
        private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { instance = it }
            }
    }
}
