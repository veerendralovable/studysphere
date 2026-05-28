package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserProgressEntity::class,
        StudyRoomEntity::class,
        RoomMessageEntity::class,
        ProductivitySessionEntity::class,
        AdminAuditLogEntity::class,
        CommunityUpdateEntity::class,
        StudyTaskEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class StudySphereDatabase : RoomDatabase() {

    abstract fun studySphereDao(): StudySphereDao

    companion object {
        @Volatile
        private var INSTANCE: StudySphereDatabase? = null

        fun getDatabase(context: Context): StudySphereDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudySphereDatabase::class.java,
                    "studysphere_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }

        fun resetDatabase() {
            synchronized(this) {
                INSTANCE?.close()
                INSTANCE = null
            }
        }
    }
}
