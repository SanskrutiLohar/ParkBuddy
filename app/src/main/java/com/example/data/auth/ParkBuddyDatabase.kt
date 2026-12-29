package com.example.data.auth

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [UserEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ParkBuddyDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao

    companion object {
        @Volatile
        private var INSTANCE: ParkBuddyDatabase? = null

        fun getInstance(context: Context): ParkBuddyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    ParkBuddyDatabase::class.java,
                    "parkbuddy.db"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
